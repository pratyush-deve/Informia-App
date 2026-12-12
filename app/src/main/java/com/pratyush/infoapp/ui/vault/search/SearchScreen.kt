package com.pratyush.infoapp.ui.vault.search

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExpandedFullScreenContainedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.pratyush.infoapp.ui.vault.VaultCategory
import com.pratyush.infoapp.ui.vault.utils.FileType
import com.pratyush.infoapp.ui.vault.utils.getFileType
import com.pratyush.infoapp.utils.primaryAttachmentUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext

private val SearchBackground = Color(0xFF121316)
private val SearchBarContainer = Color(0xFF303238)
private val SearchSecondarySurface = Color(0xFF1E2026)
private val SearchPreviewChipSurface = Color(0xFF282B33)
private val SearchEmptyIconContainer = Color(0xFF262932)
private val SearchPrimaryText = Color(0xFFF1F3F4)
private val SearchSecondaryText = Color(0xFFAEB4C0)
private val SearchAccentBlue = Color(0xFF8AB4F8)
private val SearchSelectedFilterText = Color(0xFF17243A)
private val SearchDivider = Color(0xFF393B42)

private val PrimaryFilterCategories: List<VaultCategory> = listOf(
    VaultCategory.DOCUMENTS,
    VaultCategory.IDS
)

private val OverflowFilterCategories: List<VaultCategory> = listOf(
    VaultCategory.CONTACT,
    VaultCategory.ADDRESS,
    VaultCategory.CERTIFICATES,
    VaultCategory.ARTICLES,
    VaultCategory.OTHERS,
    VaultCategory.WORK,
    VaultCategory.PASSWORDS
)

private fun VaultCategory.shortChipLabel(): String = when (this) {
    VaultCategory.DOCUMENTS -> "Docs"
    VaultCategory.IDS -> "IDs"
    VaultCategory.CONTACT -> "Contact"
    VaultCategory.ADDRESS -> "Addr"
    VaultCategory.CERTIFICATES -> "Certs"
    VaultCategory.ARTICLES -> "Art"
    VaultCategory.OTHERS -> "Others"
    VaultCategory.WORK -> "Work"
    VaultCategory.PASSWORDS -> "Pass"
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SearchScreen(
    query: String,
    selectedCategories: Set<VaultCategory>,
    results: List<VaultSearchResult>,
    isSearchActive: Boolean,
    recentSearches: List<String>,
    onQueryChange: (String) -> Unit,
    onCategoryToggle: (VaultCategory?) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onRemoveRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onBack: () -> Unit,
    onResultClick: (VaultSearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    val searchBarState = rememberSearchBarState()
    val textFieldState = rememberTextFieldState(initialText = query)
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val latestQuery by rememberUpdatedState(query)
    var hasInitializedSession by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }
            .distinctUntilChanged()
            .collect { currentText ->
                if (currentText != latestQuery) {
                    onQueryChange(currentText)
                }
            }
    }

    LaunchedEffect(query) {
        if (textFieldState.text.toString() != query) {
            textFieldState.setTextAndPlaceCursorAtEnd(query)
        }
    }

    LaunchedEffect(Unit) {
        if (!hasInitializedSession) {
            hasInitializedSession = true
            searchBarState.animateToExpanded()
            keyboardController?.show()
        } else {
            if (query.isNotEmpty()) {
                textFieldState.setTextAndPlaceCursorAtEnd(query)
            }
            delay(80)
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
        }
    }

    val isExpandedTarget = searchBarState.targetValue == SearchBarValue.Expanded
    val searchBarColors = SearchBarDefaults.colors(
        containerColor = if (isExpandedTarget) SearchBackground else SearchBarContainer,
        dividerColor = SearchDivider,
        inputFieldColors = SearchBarDefaults.inputFieldColors(
            focusedContainerColor = SearchBarContainer,
            unfocusedContainerColor = SearchBarContainer,
            disabledContainerColor = SearchBarContainer,
            focusedTextColor = SearchPrimaryText,
            unfocusedTextColor = SearchPrimaryText,
            cursorColor = SearchAccentBlue,
            focusedPlaceholderColor = SearchSecondaryText,
            unfocusedPlaceholderColor = SearchSecondaryText,
            focusedLeadingIconColor = SearchPrimaryText,
            unfocusedLeadingIconColor = SearchPrimaryText,
            focusedTrailingIconColor = SearchSecondaryText,
            unfocusedTrailingIconColor = SearchSecondaryText
        )
    )

    val inputField = @Composable {
        SearchBarDefaults.InputField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            colors = searchBarColors.inputFieldColors,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = SearchPrimaryText
            ),
            onSearch = { submittedQuery ->
                if (submittedQuery.isNotBlank()) {
                    onSearchSubmit(submittedQuery)
                }
                focusManager.clearFocus()
                keyboardController?.hide()
            },
            placeholder = {
                Text(
                    text = "Search cards, fields, documents...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SearchSecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                IconButton(
                    onClick = {
                        keyboardController?.hide()
                        onBack()
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to home",
                        tint = SearchPrimaryText
                    )
                }
            },
            trailingIcon = {
                if (textFieldState.text.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            textFieldState.clearText()
                            onQueryChange("")
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = SearchSecondaryText
                        )
                    }
                }
            }
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = SearchBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SearchBackground)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                SearchBar(
                    state = searchBarState,
                    inputField = inputField,
                    colors = searchBarColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            SearchViewContent(
                selectedCategories = selectedCategories,
                results = results,
                isSearchActive = isSearchActive,
                recentSearches = recentSearches,
                listState = listState,
                onCategoryToggle = onCategoryToggle,
                onRecentSearchClick = { recentQuery ->
                    textFieldState.setTextAndPlaceCursorAtEnd(recentQuery)
                    onQueryChange(recentQuery)
                    onSearchSubmit(recentQuery)
                },
                onRemoveRecentSearch = onRemoveRecentSearch,
                onClearRecentSearches = onClearRecentSearches,
                onResultClick = onResultClick
            )
        }
    }

    ExpandedFullScreenContainedSearchBar(
        state = searchBarState,
        inputField = inputField,
        colors = searchBarColors
    ) {
        SearchViewContent(
            selectedCategories = selectedCategories,
            results = results,
            isSearchActive = isSearchActive,
            recentSearches = recentSearches,
            listState = listState,
            onCategoryToggle = onCategoryToggle,
            onRecentSearchClick = { recentQuery ->
                textFieldState.setTextAndPlaceCursorAtEnd(recentQuery)
                onQueryChange(recentQuery)
                onSearchSubmit(recentQuery)
            },
            onRemoveRecentSearch = onRemoveRecentSearch,
            onClearRecentSearches = onClearRecentSearches,
            onResultClick = onResultClick,
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
        )
    }
}

@Composable
private fun SearchViewContent(
    selectedCategories: Set<VaultCategory>,
    results: List<VaultSearchResult>,
    isSearchActive: Boolean,
    recentSearches: List<String>,
    listState: LazyListState,
    onCategoryToggle: (VaultCategory?) -> Unit,
    onRecentSearchClick: (String) -> Unit,
    onRemoveRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onResultClick: (VaultSearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SearchBackground)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        CategoryFilterButtonGroup(
            selectedCategories = selectedCategories,
            onCategoryToggle = onCategoryToggle
        )

        Spacer(modifier = Modifier.height(10.dp))

        when {
            !isSearchActive && recentSearches.isNotEmpty() -> {
                RecentSearchesSection(
                    recentSearches = recentSearches,
                    onRecentSearchClick = onRecentSearchClick,
                    onRemoveRecentSearch = onRemoveRecentSearch,
                    onClearRecentSearches = onClearRecentSearches
                )
            }

            !isSearchActive -> {
                EmptySearchPrompt()
            }

            results.isEmpty() -> {
                NoResultsPrompt()
            }

            else -> {
                Text(
                    text = if (results.size == 1) "1 matching card" else "${results.size} matching cards",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = SearchSecondaryText,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = 4.dp,
                        end = 16.dp,
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = results,
                        key = { it.card.id }
                    ) { result ->
                        SearchResultRow(
                            result = result,
                            onClick = { onResultClick(result) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CategoryFilterButtonGroup(
    selectedCategories: Set<VaultCategory>,
    onCategoryToggle: (VaultCategory?) -> Unit
) {
    val selectedOrdered = (PrimaryFilterCategories + OverflowFilterCategories)
        .filter { it in selectedCategories }
    val unselectedPrimary = PrimaryFilterCategories
        .filter { it !in selectedCategories }
    val trailingCategories = selectedOrdered + unselectedPrimary
    var dropdownExpanded by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val chevronRotation by animateFloatAsState(
        targetValue = if (dropdownExpanded) 180f else 0f,
        label = "CategoryDropdownChevron"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. "All" leading button
        val allSelected = selectedCategories.isEmpty()
        ToggleButton(
            checked = allSelected,
            onCheckedChange = { onCategoryToggle(null) },
            modifier = Modifier
                .heightIn(min = 38.dp)
                .semantics { role = Role.Checkbox },
            shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
            colors = ToggleButtonDefaults.toggleButtonColors(
                containerColor = SearchSecondarySurface,
                contentColor = SearchPrimaryText,
                checkedContainerColor = SearchAccentBlue,
                checkedContentColor = SearchSelectedFilterText
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = "All",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (allSelected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false
            )
        }

        // 2. Direct arrow dropdown right after "All"
        Box {
            ToggleButton(
                checked = dropdownExpanded,
                onCheckedChange = { dropdownExpanded = !dropdownExpanded },
                modifier = Modifier.heightIn(min = 38.dp),
                shapes = if (trailingCategories.isEmpty()) {
                    ButtonGroupDefaults.connectedTrailingButtonShapes()
                } else {
                    ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = ToggleButtonDefaults.toggleButtonColors(
                    containerColor = SearchSecondarySurface,
                    contentColor = SearchPrimaryText,
                    checkedContainerColor = SearchAccentBlue,
                    checkedContentColor = SearchSelectedFilterText
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "More category filters",
                    modifier = Modifier
                        .size(18.dp)
                        .rotate(chevronRotation)
                )
            }

            DropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false },
                shape = RoundedCornerShape(16.dp),
                containerColor = SearchPreviewChipSurface
            ) {
                OverflowFilterCategories.forEach { category ->
                    val isSelected = category in selectedCategories
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = category.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        colors = MenuDefaults.itemColors(
                            textColor = if (isSelected) SearchAccentBlue else SearchPrimaryText,
                            leadingIconColor = if (isSelected) SearchAccentBlue else SearchSecondaryText,
                            trailingIconColor = SearchAccentBlue
                        ),
                        onClick = {
                            dropdownExpanded = false
                            onCategoryToggle(category)
                        }
                    )
                }
            }
        }

        // 3. Selected pills first, then unselected primary pills (with short labels)
        trailingCategories.forEachIndexed { index, category ->
            val selected = category in selectedCategories
            val isLast = index == trailingCategories.lastIndex

            ToggleButton(
                checked = selected,
                onCheckedChange = { onCategoryToggle(category) },
                modifier = Modifier
                    .heightIn(min = 38.dp)
                    .semantics { role = Role.Checkbox },
                shapes = if (isLast) {
                    ButtonGroupDefaults.connectedTrailingButtonShapes()
                } else {
                    ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = ToggleButtonDefaults.toggleButtonColors(
                    containerColor = SearchSecondarySurface,
                    contentColor = SearchPrimaryText,
                    checkedContainerColor = SearchAccentBlue,
                    checkedContentColor = SearchSelectedFilterText
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(5.dp))
                Text(
                    text = category.shortChipLabel(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun RecentSearchesSection(
    recentSearches: List<String>,
    onRecentSearchClick: (String) -> Unit,
    onRemoveRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Recent searches",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = SearchSecondaryText
            )
            TextButton(onClick = onClearRecentSearches) {
                Text(
                    text = "Clear all",
                    style = MaterialTheme.typography.labelLarge,
                    color = SearchAccentBlue
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                items = recentSearches,
                key = { it.lowercase() }
            ) { recentQuery ->
                Surface(
                    onClick = { onRecentSearchClick(recentQuery) },
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ListItem(
                        headlineContent = {
                            Text(
                                text = recentQuery,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingContent = {
                            IconButton(onClick = { onRemoveRecentSearch(recentQuery) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove $recentQuery from recent searches",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = Color.Transparent,
                            headlineColor = SearchPrimaryText,
                            leadingIconColor = SearchSecondaryText,
                            trailingIconColor = SearchSecondaryText
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptySearchPrompt() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                color = SearchEmptyIconContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = SearchAccentBlue.copy(alpha = 0.9f),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Search your vault",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = SearchPrimaryText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Find cards, custom fields and extracted document text in one place.",
                style = MaterialTheme.typography.bodyMedium,
                color = SearchSecondaryText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NoResultsPrompt() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                color = SearchEmptyIconContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.SearchOff,
                        contentDescription = null,
                        tint = SearchSecondaryText,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No matching information found",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = SearchPrimaryText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Try another keyword or category.",
                style = MaterialTheme.typography.bodyMedium,
                color = SearchSecondaryText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SearchResultRow(
    result: VaultSearchResult,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val category = result.category
    val isPasswordCard = category == VaultCategory.PASSWORDS
    val accessibilityLabel = if (isPasswordCard) {
        "${result.card.title}, ${category.title} card"
    } else {
        "${result.card.title}, ${category.title}, ${result.snippet}"
    }

    val primaryUriString = remember(result.card.imageUri) {
        primaryAttachmentUri(result.card.imageUri)
    }
    val primaryUri = remember(primaryUriString) {
        primaryUriString?.takeIf { it.isNotBlank() }?.let { runCatching { it.toUri() }.getOrNull() }
    }
    val fileType = remember(primaryUri) {
        primaryUri?.let { runCatching { getFileType(context, it) }.getOrNull() }
    }
    val pdfThumbnail by produceState<Bitmap?>(initialValue = null, key1 = primaryUri, key2 = fileType, key3 = isPasswordCard) {
        value = if (!isPasswordCard && fileType == FileType.PDF && primaryUri != null) {
            withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openFileDescriptor(primaryUri, "r")?.use { pfd ->
                        PdfRenderer(pfd).use { renderer ->
                            if (renderer.pageCount > 0) {
                                val page = renderer.openPage(0)
                                val targetWidth = 168
                                val targetHeight = ((page.height.toFloat() / page.width.coerceAtLeast(1)) * targetWidth)
                                    .toInt()
                                    .coerceAtLeast(1)
                                val bmp = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                                bmp.eraseColor(android.graphics.Color.WHITE)
                                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                page.close()
                                bmp
                            } else {
                                null
                            }
                        }
                    }
                }.getOrNull()
            }
        } else {
            null
        }
    }

    val previewFields = remember(result.card.id, result.card.fields, result.bestField?.id, result.snippet, isPasswordCard) {
        if (isPasswordCard) {
            emptyList()
        } else {
            result.card.fields
                .filter { field ->
                    field.value.isNotBlank() &&
                        field.id != result.bestField?.id &&
                        "${field.label}: ${field.value}" != result.snippet
                }
                .take(2)
        }
    }
    val attachmentCount = remember(result.card.attachmentNames) {
        result.card.attachmentNames
            ?.split("|")
            ?.count { it.isNotBlank() }
            ?: 0
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = SearchSecondarySurface,
        border = BorderStroke(0.5.dp, SearchDivider.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = accessibilityLabel }
    ) {
        ListItem(
            colors = ListItemDefaults.colors(
                containerColor = Color.Transparent,
                headlineColor = SearchPrimaryText,
                overlineColor = SearchSecondaryText,
                supportingColor = SearchSecondaryText,
                trailingIconColor = SearchSecondaryText
            ),
            leadingContent = {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SearchEmptyIconContainer,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        val fallbackIcon = if (!isPasswordCard && fileType == FileType.PDF) {
                            Icons.Outlined.Description
                        } else {
                            category.icon
                        }
                        Icon(
                            imageVector = fallbackIcon,
                            contentDescription = null,
                            tint = category.glowColor.copy(alpha = 0.9f),
                            modifier = Modifier.size(26.dp)
                        )
                        if (!isPasswordCard && fileType == FileType.IMAGE && primaryUri != null) {
                            AsyncImage(
                                model = primaryUri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else if (pdfThumbnail != null) {
                            Image(
                                bitmap = pdfThumbnail!!.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                }
            },
            overlineContent = {
                val metadataText = if (!result.matchLabel.isNullOrBlank() && result.matchLabel != category.title) {
                    "${category.title} · ${result.matchLabel}"
                } else {
                    category.title
                }
                Text(
                    text = metadataText,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            headlineContent = {
                Text(
                    text = buildHighlightedText(
                        text = result.card.title,
                        ranges = result.titleHighlights
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            supportingContent = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = buildHighlightedText(
                            text = result.snippet,
                            ranges = result.snippetHighlights
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SearchPrimaryText.copy(alpha = 0.86f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (previewFields.isNotEmpty() || attachmentCount > 0) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            previewFields.forEach { field ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SearchPreviewChipSurface
                                ) {
                                    Text(
                                        text = "${field.label}: ${field.value}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SearchSecondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (attachmentCount > 0) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SearchPreviewChipSurface
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AttachFile,
                                            contentDescription = null,
                                            tint = SearchSecondaryText,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = if (attachmentCount == 1) "1 attachment" else "$attachmentCount attachments",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SearchSecondaryText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (result.additionalMatchCount > 0) {
                        Text(
                            text = "+${result.additionalMatchCount} more ${if (result.additionalMatchCount == 1) "match" else "matches"}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = SearchAccentBlue
                        )
                    }
                }
            },
            trailingContent = {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Open card",
                    modifier = Modifier.size(22.dp)
                )
            }
        )
    }
}

private fun buildHighlightedText(
    text: String,
    ranges: List<TextHighlightRange>
): AnnotatedString {
    if (ranges.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        ranges.forEach { range ->
            val safeStart = range.start.coerceIn(0, text.length)
            val safeEnd = range.endExclusive.coerceIn(safeStart, text.length)
            if (safeStart < safeEnd) {
                addStyle(
                    style = SpanStyle(
                        color = SearchAccentBlue,
                        background = SearchAccentBlue.copy(alpha = 0.16f),
                        fontWeight = FontWeight.SemiBold
                    ),
                    start = safeStart,
                    end = safeEnd
                )
            }
        }
    }
}
