package com.pratyush.infoapp.ui.vault

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pratyush.infoapp.data.VaultRepository
import com.pratyush.infoapp.data.local.CardFieldType
import com.pratyush.infoapp.data.local.CardType
import com.pratyush.infoapp.data.local.RecentActivity
import com.pratyush.infoapp.data.local.VaultCard
import com.pratyush.infoapp.data.local.VaultField
import com.pratyush.infoapp.ui.vault.search.InMemoryRecentSearchStorage
import com.pratyush.infoapp.ui.vault.search.RecentSearchRepository
import com.pratyush.infoapp.ui.vault.search.VaultSearchEngine
import com.pratyush.infoapp.ui.vault.search.VaultSearchResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class VaultUiState(
    val cards: List<VaultCard> = emptyList()
)

data class EditableField(
    val id: Long = System.nanoTime(),
    val label: String = "",
    val value: String = "",
    val fieldType: CardFieldType = CardFieldType.TEXT
)

data class CardEditorState(
    val id: Long = 0L,
    val title: String = "",
    val type: CardType = CardType.CUSTOM,
    val iconKey: String = "document",
    val originalImageUri: String? = null,
    val imageUri: String? = null,
    val gradientStart: Long = 0xFF355C7D,
    val gradientEnd: Long = 0xFF6C5B7B,
    val position: Int = 0,
    val category: VaultCategory = VaultCategory.OTHERS,
    val attachmentNames: String? = null,
    val fields: List<EditableField> = listOf(EditableField()),
    val isSaving: Boolean = false
)

class VaultViewModel(
    private val repository: VaultRepository,
    private val recentSearchRepository: RecentSearchRepository = RecentSearchRepository(
        InMemoryRecentSearchStorage()
    )
) : ViewModel() {

    val uiState: StateFlow<VaultUiState> = repository.observeCards()
        .map { VaultUiState(cards = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = VaultUiState()
        )

    val recentActivities: StateFlow<List<RecentActivity>> = repository.observeRecentActivities()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _editorState = MutableStateFlow<CardEditorState?>(null)
    val editorState: StateFlow<CardEditorState?> = _editorState.asStateFlow()

    private val _lastSavedCategory = MutableStateFlow<VaultCategory?>(null)
    val lastSavedCategory: StateFlow<VaultCategory?> = _lastSavedCategory.asStateFlow()

    fun consumeLastSavedCategory() {
        _lastSavedCategory.value = null
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedSearchCategories = MutableStateFlow<Set<VaultCategory>>(emptySet())
    val selectedSearchCategories: StateFlow<Set<VaultCategory>> = _selectedSearchCategories.asStateFlow()

    val isSearchActive: StateFlow<Boolean> = _searchQuery
        .map { it.isNotBlank() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    @OptIn(FlowPreview::class)
    val searchResults: StateFlow<List<VaultSearchResult>> = combine(
        uiState.map { it.cards }.distinctUntilChanged(),
        _searchQuery.debounce(180).distinctUntilChanged(),
        _selectedSearchCategories
    ) { cards, query, categories ->
        val baseResults = VaultSearchEngine.search(
            cards = cards,
            query = query,
            selectedCategory = categories.singleOrNull()
        )
        if (categories.size > 1) {
            baseResults.filter { it.category in categories }
        } else {
            baseResults
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleSearchCategory(category: VaultCategory?) {
        if (category == null) {
            _selectedSearchCategories.value = emptySet()
        } else {
            val current = _selectedSearchCategories.value
            _selectedSearchCategories.value = if (category in current) {
                current - category
            } else {
                current + category
            }
        }
    }

    val recentSearches: StateFlow<List<String>> = recentSearchRepository.recentSearches

    fun recordRecentSearch(query: String) {
        recentSearchRepository.recordQuery(query)
    }

    fun removeRecentSearch(query: String) {
        recentSearchRepository.removeQuery(query)
    }

    fun clearRecentSearches() {
        recentSearchRepository.clearAll()
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _selectedSearchCategories.value = emptySet()
    }

    init {
        viewModelScope.launch {
            repository.seedIfEmpty()
        }
    }

    fun startCreateCard(defaultCategory: VaultCategory = VaultCategory.OTHERS) {
        _editorState.value = CardEditorState(
            title = "New Card",
            type = CardType.CUSTOM,
            iconKey = "document",
            gradientStart = 0xFF3A1C71,
            gradientEnd = 0xFFD76D77,
            category = defaultCategory,
            fields = listOf(
                EditableField(label = "Label", value = "")
            )
        )
    }

    fun startCreateCardWithAttachments(
        imageUri: String?,
        extractedText: String? = null,
        defaultCategory: VaultCategory = VaultCategory.OTHERS,
        suggestedTitle: String = "New Card"
    ) {
        val initialFields = if (!extractedText.isNullOrBlank()) {
            listOf(
                EditableField(
                    label = "Extracted Text",
                    value = extractedText.trim(),
                    fieldType = CardFieldType.MULTILINE
                )
            )
        } else {
            listOf(EditableField(label = "Label", value = ""))
        }
        _editorState.value = CardEditorState(
            title = suggestedTitle,
            type = CardType.CUSTOM,
            iconKey = "document",
            originalImageUri = null,
            imageUri = imageUri,
            gradientStart = 0xFF3A1C71,
            gradientEnd = 0xFFD76D77,
            category = defaultCategory,
            fields = initialFields
        )
    }

    fun startEditing(card: VaultCard) {
        _editorState.value = CardEditorState(
            id = card.id,
            title = card.title,
            type = card.type,
            iconKey = card.iconKey,
            originalImageUri = card.imageUri,
            imageUri = card.imageUri,
            gradientStart = card.gradientStart,
            gradientEnd = card.gradientEnd,
            position = card.position,
            category = card.toVaultCategory(),
            attachmentNames = card.attachmentNames,
            fields = card.fields.map { field ->
                EditableField(
                    id = field.id.takeIf { it != 0L } ?: System.nanoTime(),
                    label = field.label,
                    value = field.value,
                    fieldType = field.fieldType
                )
            }.ifEmpty { listOf(EditableField()) }
        )
    }

    fun startEditingById(cardId: Long) {
        viewModelScope.launch {
            val card = repository.getCardById(cardId)
            if (card != null) {
                startEditing(card)
            }
        }
    }

    fun dismissEditor() {
        _editorState.value = null
    }

    fun saveCardOrder(orderedIds: List<Long>) {
        viewModelScope.launch {
            repository.saveCardOrder(orderedIds)
        }
    }

    fun updateTitle(title: String) = updateEditor { copy(title = title) }

    fun updateGradient(start: Long, end: Long) = updateEditor {
        copy(gradientStart = start, gradientEnd = end)
    }

    fun updateCategory(category: VaultCategory) = updateEditor {
        copy(category = category)
    }

    fun updateImage(uri: String?) = updateEditor { copy(imageUri = uri) }

    fun updateFieldLabel(fieldId: Long, label: String) = updateField(fieldId) { copy(label = label) }

    fun updateFieldValue(fieldId: Long, value: String) = updateField(fieldId) { copy(value = value) }

    fun updateFieldType(fieldId: Long, fieldType: CardFieldType) = updateField(fieldId) { copy(fieldType = fieldType) }

    fun addField() = updateEditor {
        copy(fields = fields + EditableField())
    }

    fun removeField(fieldId: Long) = updateEditor {
        val updated = fields.filterNot { it.id == fieldId }.ifEmpty { listOf(EditableField()) }
        copy(fields = updated)
    }

    fun saveEditor(onSuccess: () -> Unit = {}) {
        val editor = _editorState.value ?: return
        if (editor.isSaving) return // Prevent duplicate saves
        
        _editorState.value = editor.copy(isSaving = true)
        
        viewModelScope.launch {
            try {
                repository.saveCard(
                    VaultCard(
                        id = editor.id,
                        title = editor.title.ifBlank { defaultTitle(editor.type) },
                        type = editor.type,
                        iconKey = editor.iconKey,
                        imageUri = editor.imageUri,
                        gradientStart = editor.gradientStart,
                        gradientEnd = editor.gradientEnd,
                        position = editor.position,
                        category = editor.category.id,
                        attachmentNames = if (editor.imageUri.isNullOrBlank()) null else editor.attachmentNames,
                        fields = editor.fields
                            .filter { it.label.isNotBlank() || it.value.isNotBlank() }
                            .mapIndexed { index, field ->
                                VaultField(
                                    label = field.label.ifBlank { "Field ${index + 1}" },
                                    value = field.value,
                                    fieldType = field.fieldType,
                                    position = index
                                )
                            },
                        previousImageUri = editor.originalImageUri
                    )
                )
                // Keep saving state visible for smooth transition
                delay(800)
                _lastSavedCategory.value = editor.category
                // Navigate back FIRST while keeping screen alive
                onSuccess()
                // Small extra delay so NavHost transition settles
                delay(100)
                // THEN clear editor state
                _editorState.value = null
            } catch (e: Exception) {
                // Reset saving state on error
                _editorState.value = editor.copy(isSaving = false)
            }
        }
    }

    fun deleteCard(cardId: Long, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteCard(cardId)
            onSuccess()
        }
    }

    fun recordCopiedText(card: VaultCard, field: VaultField) {
        viewModelScope.launch {
            repository.recordCopiedText(
                card = card,
                field = field,
                categoryTitle = card.toVaultCategory().title
            )
        }
    }

    fun recordPdfOpened(card: VaultCard, uriString: String, fileName: String?) {
        viewModelScope.launch {
            repository.recordPdfOpened(
                card = card,
                uriString = uriString,
                fileName = fileName,
                categoryTitle = card.toVaultCategory().title
            )
        }
    }

    fun recordImageOpened(card: VaultCard, uriString: String, fileName: String?) {
        viewModelScope.launch {
            repository.recordImageOpened(
                card = card,
                uriString = uriString,
                fileName = fileName,
                categoryTitle = card.toVaultCategory().title
            )
        }
    }

    fun removeRecentActivity(activityId: Long) {
        viewModelScope.launch {
            repository.removeRecentActivity(activityId)
        }
    }

    fun clearRecentActivities() {
        viewModelScope.launch {
            repository.clearRecentActivities()
        }
    }

    private fun updateEditor(transform: CardEditorState.() -> CardEditorState) {
        _editorState.value = _editorState.value?.transform()
    }

    private fun updateField(fieldId: Long, transform: EditableField.() -> EditableField) {
        updateEditor {
            copy(
                fields = fields.map { field ->
                    if (field.id == fieldId) field.transform() else field
                }
            )
        }
    }

    private fun defaultTitle(type: CardType): String {
        return when (type) {
            CardType.PROFILE -> "Profile"
            CardType.CONTACT -> "Contact"
            CardType.ADDRESS -> "Address"
            CardType.VEHICLE -> "Vehicle Card"
            CardType.DOCUMENT -> "Document Card"
            CardType.CERTIFICATE -> "Certificate Card"
            CardType.CUSTOM -> "Custom Card"
        }
    }

    companion object {
        fun factory(
            repository: VaultRepository,
            recentSearchRepository: RecentSearchRepository = RecentSearchRepository(
                InMemoryRecentSearchStorage()
            )
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return VaultViewModel(repository, recentSearchRepository) as T
                }
            }
        }
    }
}
