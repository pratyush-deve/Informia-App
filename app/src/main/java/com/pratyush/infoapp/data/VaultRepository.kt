package com.pratyush.infoapp.data

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import com.pratyush.infoapp.data.local.CardFieldType
import com.pratyush.infoapp.data.local.CardType
import com.pratyush.infoapp.data.local.RecentActivity
import com.pratyush.infoapp.data.local.RecentActivityEntity
import com.pratyush.infoapp.data.local.RecentActivityType
import com.pratyush.infoapp.data.local.VaultCard
import com.pratyush.infoapp.data.local.VaultCardEntity
import com.pratyush.infoapp.data.local.VaultDao
import com.pratyush.infoapp.data.local.VaultField
import com.pratyush.infoapp.data.local.VaultFieldEntity
import com.pratyush.infoapp.ui.vault.utils.getFileName
import com.pratyush.infoapp.utils.decodeImageUriGroup
import com.pratyush.infoapp.utils.encodeImageUriGroup
import com.pratyush.infoapp.utils.isImageUriGroup
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.util.UUID

class VaultRepository(
    private val dao: VaultDao,
    private val context: Context
) {
    private val attachmentDirectory by lazy {
        File(context.filesDir, "vault_attachments").apply { mkdirs() }
    }

    fun observeCards(): Flow<List<VaultCard>> {
        return dao.observeCards().map { cards ->
            cards.map { relation ->
                VaultCard(
                    id = relation.card.id,
                    title = relation.card.title,
                    type = enumValueOf(relation.card.type),
                    iconKey = relation.card.iconKey,
                    previousImageUri = relation.card.imageUri,
                    imageUri = relation.card.imageUri,
                    gradientStart = relation.card.gradientStart,
                    gradientEnd = relation.card.gradientEnd,
                    position = relation.card.position,
                    category = relation.card.category,
                    attachmentNames = relation.card.attachmentNames,
                    fields = relation.fields
                        .sortedBy { it.position }
                        .map { field ->
                            VaultField(
                                id = field.id,
                                label = field.label,
                                value = field.value,
                                fieldType = enumValueOf(field.fieldType),
                                position = field.position
                            )
                        }
                )
            }
        }
    }

    suspend fun seedIfEmpty() {
        if (dao.cardCount() > 0) return

        sampleCards().forEachIndexed { index, card ->
            saveCard(card.copy(position = index))
        }
    }

    suspend fun getCardById(cardId: Long): VaultCard? {
        val relation = dao.getCardById(cardId) ?: return null
        return VaultCard(
            id = relation.card.id,
            title = relation.card.title,
            type = enumValueOf(relation.card.type),
            iconKey = relation.card.iconKey,
            previousImageUri = relation.card.imageUri,
            imageUri = relation.card.imageUri,
            gradientStart = relation.card.gradientStart,
            gradientEnd = relation.card.gradientEnd,
            position = relation.card.position,
            category = relation.card.category,
            attachmentNames = relation.card.attachmentNames,
            fields = relation.fields
                .sortedBy { it.position }
                .map { field ->
                    VaultField(
                        id = field.id,
                        label = field.label,
                        value = field.value,
                        fieldType = enumValueOf(field.fieldType),
                        position = field.position
                    )
                }
        )
    }

    suspend fun saveCard(card: VaultCard) {
        val resolvedAttachmentNames = resolveAttachmentNames(
            sourceUri = card.imageUri,
            existingNames = card.attachmentNames
        )
        val storedAttachment = persistAttachment(
            sourceUri = card.imageUri,
            previousUri = card.previousImageUri
        )
        val position = if (card.id == 0L) dao.lastCardPosition() + 1 else card.position
        val entity = VaultCardEntity(
            id = card.id,
            title = card.title,
            type = card.type.name,
            iconKey = card.iconKey,
            imageUri = storedAttachment,
            gradientStart = card.gradientStart,
            gradientEnd = card.gradientEnd,
            position = position,
            category = card.category,
            attachmentNames = resolvedAttachmentNames
        )
        val cardId = if (card.id == 0L) {
            dao.insertCard(entity)
        } else {
            dao.updateCard(entity)
            card.id
        }

        dao.deleteFieldsForCard(cardId)
        dao.insertFields(
            card.fields.mapIndexed { index, field ->
                VaultFieldEntity(
                    cardId = cardId,
                    label = field.label,
                    value = field.value,
                    fieldType = field.fieldType.name,
                    position = index
                )
            }
        )
        if (card.id != 0L && storedAttachment.isNullOrBlank()) {
            dao.deleteAttachmentRecentActivities(card.id)
        }
    }

    suspend fun deleteCard(cardId: Long) {
        val card = dao.getCardById(cardId)
        if (card != null) {
            deleteManagedAttachments(card.card.imageUri)
        }
        dao.deleteRecentActivitiesForCard(cardId)
        dao.deleteFieldsForCard(cardId)
        dao.deleteCard(cardId)
    }

    suspend fun saveCardOrder(orderedIds: List<Long>) {
        dao.updateCardPositions(orderedIds)
    }

    fun observeRecentActivities(limit: Int = MAX_RECENT_ACTIVITIES): Flow<List<RecentActivity>> {
        return dao.observeRecentActivities(limit).map { entities ->
            entities.mapNotNull { entity ->
                runCatching {
                    RecentActivity(
                        id = entity.id,
                        activityType = RecentActivityType.valueOf(entity.activityType),
                        resourceKey = entity.resourceKey,
                        sourceCardId = entity.sourceCardId,
                        sourceCardTitle = entity.sourceCardTitle,
                        sourceCategory = entity.sourceCategory,
                        fieldLabel = entity.fieldLabel,
                        copiedText = entity.copiedText,
                        attachmentUri = entity.attachmentUri,
                        attachmentName = entity.attachmentName,
                        timestamp = entity.timestamp
                    )
                }.getOrNull()
            }
        }
    }

    suspend fun recordCopiedText(
        card: VaultCard,
        field: VaultField,
        categoryTitle: String,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val text = field.value.trim()
        if (text.isBlank()) return
        val resourceKey = "copy:${card.id}:${field.id}"
        upsertRecent(
            RecentActivityEntity(
                id = dao.getRecentActivityByKey(resourceKey)?.id ?: 0L,
                activityType = RecentActivityType.COPIED_TEXT.name,
                resourceKey = resourceKey,
                sourceCardId = card.id,
                sourceCardTitle = card.title,
                sourceCategory = categoryTitle,
                fieldLabel = field.label.ifBlank { null },
                copiedText = text,
                timestamp = nowMillis
            )
        )
    }

    suspend fun recordPdfOpened(
        card: VaultCard,
        uriString: String,
        fileName: String?,
        categoryTitle: String,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        if (uriString.isBlank()) return
        val resourceKey = "pdf:${card.id}:$uriString"
        upsertRecent(
            RecentActivityEntity(
                id = dao.getRecentActivityByKey(resourceKey)?.id ?: 0L,
                activityType = RecentActivityType.PDF_OPENED.name,
                resourceKey = resourceKey,
                sourceCardId = card.id,
                sourceCardTitle = card.title,
                sourceCategory = categoryTitle,
                attachmentUri = uriString,
                attachmentName = fileName?.takeIf { it.isNotBlank() } ?: "PDF Document",
                timestamp = nowMillis
            )
        )
    }

    suspend fun recordImageOpened(
        card: VaultCard,
        uriString: String,
        fileName: String?,
        categoryTitle: String,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        if (uriString.isBlank()) return
        val resourceKey = "img:${card.id}:$uriString"
        upsertRecent(
            RecentActivityEntity(
                id = dao.getRecentActivityByKey(resourceKey)?.id ?: 0L,
                activityType = RecentActivityType.IMAGE_OPENED.name,
                resourceKey = resourceKey,
                sourceCardId = card.id,
                sourceCardTitle = card.title,
                sourceCategory = categoryTitle,
                attachmentUri = uriString,
                attachmentName = fileName?.takeIf { it.isNotBlank() } ?: "Image",
                timestamp = nowMillis
            )
        )
    }

    suspend fun removeRecentActivity(activityId: Long) {
        dao.deleteRecentActivity(activityId)
    }

    suspend fun clearRecentActivities() {
        dao.clearRecentActivities()
    }

    private suspend fun upsertRecent(entity: RecentActivityEntity) {
        dao.upsertRecentActivity(entity)
        dao.trimRecentActivitiesToLimit(MAX_RECENT_ACTIVITIES)
    }

    companion object {
        const val MAX_RECENT_ACTIVITIES = 5
    }

    private fun resolveAttachmentNames(
        sourceUri: String?,
        existingNames: String?
    ): String? {
        if (sourceUri.isNullOrBlank()) return null
        val uris = decodeImageUriGroup(sourceUri)
        val extracted = uris.mapNotNull { uriStr ->
            if (isManagedAttachment(uriStr)) {
                null
            } else {
                val parsed = Uri.parse(uriStr)
                if (parsed.scheme == "content") {
                    runCatching { getFileName(context, parsed) }.getOrNull()
                        ?.takeIf { it.isNotBlank() && !it.startsWith("staged_") }
                } else {
                    null
                }
            }
        }
        val existingList = existingNames
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            .orEmpty()
        val combined = (existingList + extracted).distinct()
        return combined.takeIf { it.isNotEmpty() }?.joinToString(", ")
    }

    private fun persistAttachment(
        sourceUri: String?,
        previousUri: String?
    ): String? {
        if (sourceUri.isNullOrBlank()) {
            deleteManagedAttachments(previousUri)
            return null
        }

        if (isImageUriGroup(sourceUri)) {
            val persistedUris = decodeImageUriGroup(sourceUri).mapNotNull { uri ->
                persistSingleAttachment(uri, previousUri = null)
            }
            deleteManagedAttachmentsExcept(previousUri, persistedUris.toSet())
            return encodeImageUriGroup(persistedUris)
        }

        deleteManagedAttachmentsExcept(previousUri, setOf(sourceUri))
        return persistSingleAttachment(sourceUri, previousUri)
    }

    private fun persistSingleAttachment(
        sourceUri: String,
        previousUri: String?
    ): String? {
        if (isManagedAttachment(sourceUri)) {
            return sourceUri
        }

        val source = Uri.parse(sourceUri)
        val extension = resolveExtension(source)
        val targetFile = File(attachmentDirectory, "${UUID.randomUUID()}.$extension")

        context.contentResolver.openInputStream(source)?.use { input ->
            targetFile.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: return previousUri

        deleteManagedAttachments(previousUri)
        return Uri.fromFile(targetFile).toString()
    }

    private fun resolveExtension(uri: Uri): String {
        val mimeType = context.contentResolver.getType(uri)
        val mimeExtension = mimeType?.let(MimeTypeMap.getSingleton()::getExtensionFromMimeType)
        if (!mimeExtension.isNullOrBlank()) return mimeExtension

        val path = uri.lastPathSegment.orEmpty()
        val dotIndex = path.lastIndexOf('.')
        return if (dotIndex != -1 && dotIndex < path.lastIndex) {
            path.substring(dotIndex + 1)
        } else {
            "bin"
        }
    }

    private fun isManagedAttachment(uriString: String): Boolean {
        val uri = Uri.parse(uriString)
        val path = uri.path ?: return false
        return path.startsWith(attachmentDirectory.absolutePath)
    }

    private fun deleteIfManaged(uriString: String?) {
        if (uriString.isNullOrBlank() || !isManagedAttachment(uriString)) return
        runCatching {
            File(Uri.parse(uriString).path.orEmpty()).delete()
        }
    }

    private fun deleteManagedAttachments(uriString: String?) {
        decodeImageUriGroup(uriString).forEach { uri ->
            deleteIfManaged(uri)
        }
    }

    private fun deleteManagedAttachmentsExcept(uriString: String?, retainedUris: Set<String>) {
        decodeImageUriGroup(uriString)
            .filterNot { it in retainedUris }
            .forEach { uri ->
                deleteIfManaged(uri)
            }
    }

    private fun sampleCards(): List<VaultCard> {
        return listOf(
            VaultCard(
                title = "Identity",
                type = CardType.PROFILE,
                iconKey = "person",
                gradientStart = 0xFF355C7D,
                gradientEnd = 0xFF6C5B7B,
                fields = listOf(
                    VaultField(label = "Full Name", value = "")
                )
            ),
            VaultCard(
                title = "Connect",
                type = CardType.CONTACT,
                iconKey = "contact",
                gradientStart = 0xFF134E5E,
                gradientEnd = 0xFF71B280,
                fields = listOf(
                    VaultField(label = "Phone Number", value = "", fieldType = CardFieldType.PHONE),
                    VaultField(label = "Email Address", value = "", fieldType = CardFieldType.EMAIL),
                    VaultField(label = "Designation", value = ""),
                    VaultField(label = "Company / Institute", value = "")
                )
            )
        )
    }
}
