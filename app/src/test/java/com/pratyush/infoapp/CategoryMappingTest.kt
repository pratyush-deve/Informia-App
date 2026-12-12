package com.pratyush.infoapp

import android.content.ContextWrapper
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pratyush.infoapp.data.VaultRepository
import com.pratyush.infoapp.data.local.CardType
import com.pratyush.infoapp.data.local.CardWithFields
import com.pratyush.infoapp.data.local.RecentActivityEntity
import com.pratyush.infoapp.data.local.RecentActivityType
import com.pratyush.infoapp.data.local.VaultCard
import com.pratyush.infoapp.data.local.VaultCardEntity
import com.pratyush.infoapp.data.local.VaultDao
import com.pratyush.infoapp.data.local.VaultDatabase
import com.pratyush.infoapp.data.local.VaultField
import com.pratyush.infoapp.data.local.VaultFieldEntity
import com.pratyush.infoapp.ui.vault.VaultCategory
import com.pratyush.infoapp.ui.vault.circularShortestDelta
import com.pratyush.infoapp.ui.vault.toVaultCategory
import com.pratyush.infoapp.ui.vault.utils.iconFor
import com.pratyush.infoapp.utils.DocumentScanOcrHelper
import com.pratyush.infoapp.utils.OcrResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy
import java.util.Locale

class CategoryMappingTest {

    private fun cardWithType(
        id: Long = 1L,
        type: CardType,
        title: String = "Any Title",
        iconKey: String = "document",
        category: String? = null
    ): VaultCard {
        return VaultCard(
            id = id,
            title = title,
            type = type,
            iconKey = iconKey,
            gradientStart = 0xFF355C7D,
            gradientEnd = 0xFF6C5B7B,
            category = category
        )
    }

    @Test
    fun exactlyNineCategoriesExistAndFinanceAccountsAreAbsent() {
        val entries = VaultCategory.entries
        assertEquals(9, entries.size)
        assertEquals(
            listOf(
                "documents",
                "ids",
                "contact",
                "address",
                "certificates",
                "articles",
                "others",
                "work",
                "passwords"
            ),
            entries.map { it.id }
        )
        assertTrue(entries.none { it.id.equals("finance", ignoreCase = true) })
        assertTrue(entries.none { it.id.equals("accounts", ignoreCase = true) })
        assertTrue(entries.none { it.title.equals("Finance", ignoreCase = true) })
        assertTrue(entries.none { it.title.equals("Accounts", ignoreCase = true) })
    }

    @Test
    fun legacyNullCategoryMapsDeterministicallyWithoutTitleGuessing() {
        assertEquals(VaultCategory.IDS, cardWithType(type = CardType.PROFILE, title = "Work").toVaultCategory())
        assertEquals(VaultCategory.CONTACT, cardWithType(type = CardType.CONTACT, title = "Certificate").toVaultCategory())
        assertEquals(VaultCategory.ADDRESS, cardWithType(type = CardType.ADDRESS, title = "Docs").toVaultCategory())
        assertEquals(VaultCategory.OTHERS, cardWithType(type = CardType.VEHICLE, title = "ID").toVaultCategory())
        assertEquals(VaultCategory.DOCUMENTS, cardWithType(type = CardType.DOCUMENT, title = "Random").toVaultCategory())
        assertEquals(VaultCategory.CERTIFICATES, cardWithType(type = CardType.CERTIFICATE, title = "Custom").toVaultCategory())
        assertEquals(VaultCategory.OTHERS, cardWithType(type = CardType.CUSTOM, title = "Passwords").toVaultCategory())
    }

    @Test
    fun explicitCategoryOverridesLegacyCardTypeAndAppearanceStaysIndependent() {
        val customAsPasswords = cardWithType(
            type = CardType.CUSTOM,
            iconKey = "person",
            category = VaultCategory.PASSWORDS.id
        )
        val profileAsWork = cardWithType(
            type = CardType.PROFILE,
            iconKey = "vehicle",
            category = VaultCategory.WORK.id
        )

        assertEquals(VaultCategory.PASSWORDS, customAsPasswords.toVaultCategory())
        assertEquals("person", customAsPasswords.iconKey)
        assertEquals(VaultCategory.WORK, profileAsWork.toVaultCategory())
        assertEquals("vehicle", profileAsWork.iconKey)
    }

    @Test
    fun categoryFromIdFallsBackToOthers() {
        assertEquals(VaultCategory.DOCUMENTS, VaultCategory.fromId("documents"))
        assertEquals(VaultCategory.PASSWORDS, VaultCategory.fromId("passwords"))
        assertEquals(VaultCategory.WORK, VaultCategory.fromId("work"))
        assertEquals(VaultCategory.OTHERS, VaultCategory.fromId("finance"))
        assertEquals(VaultCategory.OTHERS, VaultCategory.fromId("accounts"))
        assertEquals(VaultCategory.OTHERS, VaultCategory.fromId("unknown"))
        assertEquals(VaultCategory.OTHERS, VaultCategory.fromId(null))
    }

    @Test
    fun migration1To2AddsColumnAndBackfillsWithoutDestructiveSql() {
        val executedSql = mutableListOf<String>()
        val dbProxy = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL" && args != null && args.isNotEmpty()) {
                executedSql.add(args[0] as String)
            }
            when (method.returnType) {
                Boolean::class.javaPrimitiveType -> false
                Int::class.javaPrimitiveType -> 0
                Long::class.javaPrimitiveType -> 0L
                else -> null
            }
        } as SupportSQLiteDatabase

        assertEquals(1, VaultDatabase.MIGRATION_1_2.startVersion)
        assertEquals(2, VaultDatabase.MIGRATION_1_2.endVersion)

        VaultDatabase.MIGRATION_1_2.migrate(dbProxy)

        assertEquals(2, executedSql.size)
        assertTrue(executedSql[0].contains("ALTER TABLE vault_cards ADD COLUMN category TEXT"))
        assertTrue(executedSql[1].contains("UPDATE vault_cards SET category = CASE type"))
        assertTrue(executedSql[1].contains("WHEN 'DOCUMENT' THEN 'documents'"))
        assertTrue(executedSql[1].contains("WHEN 'PROFILE' THEN 'ids'"))
        assertTrue(executedSql[1].contains("WHEN 'CONTACT' THEN 'contact'"))
        assertTrue(executedSql[1].contains("WHEN 'ADDRESS' THEN 'address'"))
        assertTrue(executedSql[1].contains("WHEN 'CERTIFICATE' THEN 'certificates'"))
        assertTrue(executedSql[1].contains("WHEN 'VEHICLE' THEN 'others'"))
        assertTrue(executedSql[1].contains("WHEN 'CUSTOM' THEN 'others'"))
        executedSql.forEach { sql ->
            val upper = sql.uppercase(Locale.US)
            assertFalse(upper.contains("DROP "))
            assertFalse(upper.contains("DELETE "))
            assertFalse(upper.contains("TRUNCATE "))
        }
    }

    @Test
    fun repositorySupportsAllNineCategoriesReassignmentCountsAndAppearanceIndependence() = runBlocking {
        val fakeDao = FakeVaultDao()
        val repo = VaultRepository(fakeDao, ContextWrapper(null))

        // Assign one card to each of the 9 categories with independent appearance
        VaultCategory.entries.forEachIndexed { index, category ->
            repo.saveCard(
                VaultCard(
                    title = "Card ${category.title}",
                    type = CardType.CUSTOM,
                    iconKey = if (index % 2 == 0) "badge" else "vehicle",
                    gradientStart = 0xFF3A1C71,
                    gradientEnd = 0xFFD76D77,
                    category = category.id,
                    fields = listOf(VaultField(label = "Key", value = "Val-$index"))
                )
            )
        }

        val allCards = repo.observeCards().first()
        assertEquals(9, allCards.size)
        val initialCounts = allCards.groupingBy { it.toVaultCategory() }.eachCount()
        VaultCategory.entries.forEach { category ->
            assertEquals(1, initialCounts[category])
        }

        // Reassign "Card Others" -> Passwords without duplicating or altering appearance/fields
        val othersCard = allCards.first { it.toVaultCategory() == VaultCategory.OTHERS }
        repo.saveCard(othersCard.copy(category = VaultCategory.PASSWORDS.id))

        val updatedCards = repo.observeCards().first()
        assertEquals(9, updatedCards.size)
        val reassigned = updatedCards.first { it.id == othersCard.id }
        assertEquals(VaultCategory.PASSWORDS, reassigned.toVaultCategory())
        assertEquals(othersCard.iconKey, reassigned.iconKey)
        assertEquals(othersCard.gradientStart, reassigned.gradientStart)
        assertEquals(1, reassigned.fields.size)
        assertEquals(othersCard.fields[0].value, reassigned.fields[0].value)

        val updatedCounts = updatedCards.groupingBy { it.toVaultCategory() }.eachCount()
        assertEquals(null, updatedCounts[VaultCategory.OTHERS])
        assertEquals(2, updatedCounts[VaultCategory.PASSWORDS])
    }

    @Test
    fun allNineCategoriesUseExpectedMaterial3RoundedIconsAndAutoUpdateOnReassign() = runBlocking {
        assertEquals(Icons.Rounded.Folder, VaultCategory.DOCUMENTS.icon)
        assertEquals(Icons.Rounded.Badge, VaultCategory.IDS.icon)
        assertEquals(Icons.Rounded.ContactPhone, VaultCategory.CONTACT.icon)
        assertEquals(Icons.Rounded.LocationOn, VaultCategory.ADDRESS.icon)
        assertEquals(Icons.Rounded.WorkspacePremium, VaultCategory.CERTIFICATES.icon)
        assertEquals(Icons.Rounded.Newspaper, VaultCategory.ARTICLES.icon)
        assertEquals(Icons.Rounded.GridView, VaultCategory.OTHERS.icon)
        assertEquals(Icons.Rounded.Work, VaultCategory.WORK.icon)
        assertEquals(Icons.Rounded.Key, VaultCategory.PASSWORDS.icon)

        VaultCategory.entries.forEach { category ->
            assertEquals(category.icon, iconFor(category.id))
        }

        // Legacy iconKey is preserved in DB, while displayed icon updates automatically with category
        val fakeDao = FakeVaultDao()
        val repo = VaultRepository(fakeDao, ContextWrapper(null))
        repo.saveCard(
            VaultCard(
                title = "Secret",
                type = CardType.DOCUMENT,
                iconKey = "legacy_person_icon",
                gradientStart = 0xFF112233,
                gradientEnd = 0xFF445566,
                category = VaultCategory.DOCUMENTS.id
            )
        )
        val saved = repo.observeCards().first().single()
        assertEquals("legacy_person_icon", saved.iconKey)
        assertEquals(Icons.Rounded.Folder, saved.toVaultCategory().icon)

        // Reassign Documents -> Passwords
        repo.saveCard(saved.copy(category = VaultCategory.PASSWORDS.id))
        val reassigned = repo.observeCards().first().single()
        assertEquals("legacy_person_icon", reassigned.iconKey)
        assertEquals(0xFF112233, reassigned.gradientStart)
        assertEquals(Icons.Rounded.Key, reassigned.toVaultCategory().icon)
    }

    @Test
    fun ocrPageFormattingAndErrorFallbackBehaveCorrectly() {
        assertEquals("", DocumentScanOcrHelper.formatRecognizedPages(emptyList()))
        assertEquals("", DocumentScanOcrHelper.formatRecognizedPages(listOf("   ", "\n")))
        assertEquals(
            "Single Page Text",
            DocumentScanOcrHelper.formatRecognizedPages(listOf("  Single Page Text  "))
        )
        assertEquals(
            "--- Page 1 ---\nFirst\n\n--- Page 2 ---\nSecond",
            DocumentScanOcrHelper.formatRecognizedPages(listOf("First", "  ", "Second"))
        )

        val fallback = OcrResult(text = null, hadError = true)
        assertEquals(null, fallback.text)
        assertTrue(fallback.hadError)
    }

    @Test
    fun circularShortestDeltaResolvesAllNineCategoriesWithMinimalSteps() {
        val count = VaultCategory.entries.size
        assertEquals(9, count)

        // From Documents (0) -> Passwords (8): shortest circular path is -1 (wrap left)
        assertEquals(-1, circularShortestDelta(0, 8, count))
        // From Passwords (8) -> Documents (0): shortest circular path is +1 (wrap right)
        assertEquals(1, circularShortestDelta(8, 0, count))
        // Same category: 0 steps
        VaultCategory.entries.indices.forEach { idx ->
            assertEquals(0, circularShortestDelta(idx, idx, count))
        }
        // Every target is within half-ring [-4, +4]
        VaultCategory.entries.indices.forEach { from ->
            VaultCategory.entries.indices.forEach { to ->
                val delta = circularShortestDelta(from, to, count)
                assertTrue(delta in -4..4)
                assertEquals(to, (((from + delta) % count) + count) % count)
            }
        }
    }

    @Test
    fun migration2To3CreatesRecentActivitiesTableNonDestructively() {
        val executedSql = mutableListOf<String>()
        val dbProxy = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL" && args != null && args.isNotEmpty()) {
                executedSql.add(args[0] as String)
            }
            when (method.returnType) {
                Boolean::class.javaPrimitiveType -> false
                Int::class.javaPrimitiveType -> 0
                Long::class.javaPrimitiveType -> 0L
                else -> null
            }
        } as SupportSQLiteDatabase

        assertEquals(2, VaultDatabase.MIGRATION_2_3.startVersion)
        assertEquals(3, VaultDatabase.MIGRATION_2_3.endVersion)

        VaultDatabase.MIGRATION_2_3.migrate(dbProxy)

        assertEquals(3, executedSql.size)
        assertTrue(executedSql[0].contains("CREATE TABLE IF NOT EXISTS recent_activities"))
        assertTrue(executedSql[1].contains("CREATE UNIQUE INDEX IF NOT EXISTS index_recent_activities_resourceKey"))
        assertTrue(executedSql[2].contains("CREATE INDEX IF NOT EXISTS index_recent_activities_timestamp"))
        executedSql.forEach { sql ->
            val upper = sql.uppercase(Locale.US)
            assertFalse(upper.contains("DROP "))
            assertFalse(upper.contains("DELETE "))
            assertFalse(upper.contains("TRUNCATE "))
        }
    }

    @Test
    fun migration3To4AddsAttachmentNamesNonDestructively() {
        val executedSql = mutableListOf<String>()
        val dbProxy = Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            if (method.name == "execSQL" && args != null && args.isNotEmpty()) {
                executedSql.add(args[0] as String)
            }
            when (method.returnType) {
                Boolean::class.javaPrimitiveType -> false
                Int::class.javaPrimitiveType -> 0
                Long::class.javaPrimitiveType -> 0L
                else -> null
            }
        } as SupportSQLiteDatabase

        assertEquals(3, VaultDatabase.MIGRATION_3_4.startVersion)
        assertEquals(4, VaultDatabase.MIGRATION_3_4.endVersion)

        VaultDatabase.MIGRATION_3_4.migrate(dbProxy)

        assertEquals(1, executedSql.size)
        assertTrue(executedSql[0].contains("ALTER TABLE vault_cards ADD COLUMN attachmentNames TEXT DEFAULT NULL"))
    }

    @Test
    fun recentActivitiesTrackCopyPdfImageDeduplicateBoundToFiveAndPreserveCards() = runBlocking {
        val fakeDao = FakeVaultDao()
        val repo = VaultRepository(fakeDao, ContextWrapper(null))

        repo.saveCard(
            VaultCard(
                id = 0L,
                title = "Education Details",
                type = CardType.DOCUMENT,
                iconKey = "document",
                gradientStart = 0xFF3A1C71,
                gradientEnd = 0xFFD76D77,
                category = VaultCategory.DOCUMENTS.id,
                fields = listOf(
                    VaultField(id = 10L, label = "Degree", value = "B.Tech CS"),
                    VaultField(id = 11L, label = "College", value = "KIIT")
                )
            )
        )
        repo.saveCard(
            VaultCard(
                id = 0L,
                title = "Passport",
                type = CardType.PROFILE,
                iconKey = "badge",
                gradientStart = 0xFF3A1C71,
                gradientEnd = 0xFFD76D77,
                category = VaultCategory.IDS.id,
                fields = listOf(
                    VaultField(id = 20L, label = "Number", value = "Z998877"),
                    VaultField(id = 21L, label = "Country", value = "India")
                )
            )
        )
        val savedCards = repo.observeCards().first()
        val card1 = savedCards[0]
        val card2 = savedCards[1]

        // Record 6 distinct activities -> bounded to 5 newest, newest first
        repo.recordCopiedText(card1, card1.fields[0], "Documents", nowMillis = 100L)
        repo.recordPdfOpened(card1, "file:///doc1.pdf", "Degree.pdf", "Documents", nowMillis = 200L)
        repo.recordImageOpened(card2, "file:///id1.jpg", "Front.jpg", "IDs", nowMillis = 300L)
        repo.recordCopiedText(card1, card1.fields[1], "Documents", nowMillis = 400L)
        repo.recordCopiedText(card2, card2.fields[0], "IDs", nowMillis = 500L)
        repo.recordCopiedText(card2, card2.fields[1], "IDs", nowMillis = 600L)

        var recents = repo.observeRecentActivities().first()
        assertEquals(5, recents.size)
        assertEquals(600L, recents[0].timestamp)
        assertEquals("India", recents[0].copiedText)
        assertTrue(recents.none { it.timestamp == 100L })

        // Re-opening existing PDF moves it to top without creating a duplicate
        repo.recordPdfOpened(card1, "file:///doc1.pdf", "Degree.pdf", "Documents", nowMillis = 700L)
        recents = repo.observeRecentActivities().first()
        assertEquals(5, recents.size)
        assertEquals(RecentActivityType.PDF_OPENED, recents[0].activityType)
        assertEquals("Degree.pdf", recents[0].attachmentName)
        assertEquals(1, recents.count { it.resourceKey == "pdf:1:file:///doc1.pdf" })

        // Deleting card1 removes card1's recent entries without affecting card2's entries
        repo.deleteCard(1L)
        recents = repo.observeRecentActivities().first()
        assertTrue(recents.none { it.sourceCardId == 1L })
        assertTrue(recents.any { it.sourceCardId == 2L })

        // Clearing recent history preserves saved card2
        repo.clearRecentActivities()
        assertEquals(0, repo.observeRecentActivities().first().size)
        assertEquals(1, repo.observeCards().first().size)
    }

    private class FakeVaultDao : VaultDao {
        private var nextCardId = 1L
        private var nextFieldId = 1L
        private var nextRecentId = 1L
        private val cards = mutableListOf<VaultCardEntity>()
        private val fields = mutableListOf<VaultFieldEntity>()
        private val recents = mutableListOf<RecentActivityEntity>()
        private val flow = MutableStateFlow<List<CardWithFields>>(emptyList())
        private val recentFlow = MutableStateFlow<List<RecentActivityEntity>>(emptyList())

        private fun emit() {
            flow.value = cards
                .sortedWith(compareBy<VaultCardEntity> { it.position }.thenBy { it.id })
                .map { card ->
                    CardWithFields(
                        card = card,
                        fields = fields.filter { it.cardId == card.id }.sortedBy { it.position }
                    )
                }
        }

        private fun emitRecents() {
            recentFlow.value = recents
                .sortedWith(compareByDescending<RecentActivityEntity> { it.timestamp }.thenByDescending { it.id })
        }

        override fun observeCards(): Flow<List<CardWithFields>> = flow

        override suspend fun getCardById(cardId: Long): CardWithFields? {
            val card = cards.firstOrNull { it.id == cardId } ?: return null
            return CardWithFields(
                card = card,
                fields = fields.filter { it.cardId == cardId }.sortedBy { it.position }
            )
        }

        override suspend fun cardCount(): Int = cards.size

        override suspend fun insertCard(card: VaultCardEntity): Long {
            val id = if (card.id == 0L) nextCardId++ else card.id
            cards.add(card.copy(id = id))
            emit()
            return id
        }

        override suspend fun updateCard(card: VaultCardEntity) {
            val idx = cards.indexOfFirst { it.id == card.id }
            if (idx != -1) {
                cards[idx] = card
                emit()
            }
        }

        override suspend fun insertFields(fields: List<VaultFieldEntity>) {
            fields.forEach { field ->
                val id = if (field.id == 0L) nextFieldId++ else field.id
                this.fields.add(field.copy(id = id))
            }
            emit()
        }

        override suspend fun deleteFieldsForCard(cardId: Long) {
            fields.removeAll { it.cardId == cardId }
            emit()
        }

        override suspend fun deleteCard(cardId: Long) {
            cards.removeAll { it.id == cardId }
            emit()
        }

        override suspend fun lastCardPosition(): Int {
            return cards.maxOfOrNull { it.position } ?: -1
        }

        override fun observeRecentActivities(limit: Int): Flow<List<RecentActivityEntity>> {
            return kotlinx.coroutines.flow.flow {
                recentFlow.collect { list -> emit(list.take(limit)) }
            }
        }

        override suspend fun getRecentActivityByKey(resourceKey: String): RecentActivityEntity? {
            return recents.firstOrNull { it.resourceKey == resourceKey }
        }

        override suspend fun upsertRecentActivity(activity: RecentActivityEntity) {
            recents.removeAll { it.resourceKey == activity.resourceKey || (activity.id != 0L && it.id == activity.id) }
            val assignedId = if (activity.id == 0L) nextRecentId++ else activity.id
            recents.add(activity.copy(id = assignedId))
            emitRecents()
        }

        override suspend fun trimRecentActivitiesToLimit(limit: Int) {
            val kept = recents
                .sortedWith(compareByDescending<RecentActivityEntity> { it.timestamp }.thenByDescending { it.id })
                .take(limit)
                .map { it.id }
                .toSet()
            recents.removeAll { it.id !in kept }
            emitRecents()
        }

        override suspend fun deleteRecentActivitiesForCard(cardId: Long) {
            recents.removeAll { it.sourceCardId == cardId }
            emitRecents()
        }

        override suspend fun deleteAttachmentRecentActivities(cardId: Long) {
            recents.removeAll {
                it.sourceCardId == cardId &&
                    (it.activityType == RecentActivityType.PDF_OPENED.name || it.activityType == RecentActivityType.IMAGE_OPENED.name)
            }
            emitRecents()
        }

        override suspend fun deleteRecentActivity(activityId: Long) {
            recents.removeAll { it.id == activityId }
            emitRecents()
        }

        override suspend fun clearRecentActivities() {
            recents.clear()
            emitRecents()
        }
    }
}
