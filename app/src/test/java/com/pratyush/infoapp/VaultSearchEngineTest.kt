package com.pratyush.infoapp

import com.pratyush.infoapp.data.local.CardFieldType
import com.pratyush.infoapp.data.local.CardType
import com.pratyush.infoapp.data.local.VaultCard
import com.pratyush.infoapp.data.local.VaultField
import com.pratyush.infoapp.ui.vault.VaultCategory
import com.pratyush.infoapp.ui.vault.search.SearchMatchType
import com.pratyush.infoapp.ui.vault.search.VaultSearchEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VaultSearchEngineTest {

    private fun sampleCard(
        id: Long,
        title: String,
        category: VaultCategory = VaultCategory.OTHERS,
        position: Int = id.toInt(),
        attachmentNames: String? = null,
        fields: List<VaultField> = emptyList()
    ): VaultCard {
        return VaultCard(
            id = id,
            title = title,
            type = CardType.CUSTOM,
            iconKey = "document",
            gradientStart = 0xFF3A1C71,
            gradientEnd = 0xFFD76D77,
            position = position,
            category = category.id,
            attachmentNames = attachmentNames,
            fields = fields
        )
    }

    @Test
    fun emptyAndWhitespaceQueriesReturnEmpty() {
        val cards = listOf(sampleCard(1L, "Passport"))
        assertTrue(VaultSearchEngine.search(cards, "").isEmpty())
        assertTrue(VaultSearchEngine.search(cards, "   \n\t  ").isEmpty())
    }

    @Test
    fun rankingFollowsExactPriorityHierarchyWithStableTieBreak() {
        val exactTitle = sampleCard(8L, "Passport", VaultCategory.IDS, position = 8)
        val partialTitle = sampleCard(7L, "Passport Details", VaultCategory.IDS, position = 7)
        val exactLabel = sampleCard(
            6L,
            "Travel Info",
            VaultCategory.DOCUMENTS,
            position = 6,
            fields = listOf(VaultField(1L, "Passport", "Ready"))
        )
        val partialLabel = sampleCard(
            5L,
            "ID Bundle",
            VaultCategory.IDS,
            position = 5,
            fields = listOf(VaultField(2L, "Passport Number", "P8123456"))
        )
        val fieldValue = sampleCard(
            4L,
            "Embassy Record",
            VaultCategory.CONTACT,
            position = 4,
            fields = listOf(VaultField(3L, "Note", "Bring passport copy"))
        )
        val ocrMatch = sampleCard(
            3L,
            "Scanned Application",
            VaultCategory.DOCUMENTS,
            position = 3,
            fields = listOf(
                VaultField(
                    4L,
                    "Extracted Text",
                    "Government of India Passport Office",
                    fieldType = CardFieldType.MULTILINE
                )
            )
        )
        val attachmentMatch = sampleCard(
            2L,
            "PDF Upload",
            VaultCategory.DOCUMENTS,
            position = 2,
            attachmentNames = "passport_scan_2026.pdf"
        )

        val shuffled = listOf(
            attachmentMatch,
            ocrMatch,
            fieldValue,
            partialLabel,
            exactLabel,
            partialTitle,
            exactTitle
        )
        val results = VaultSearchEngine.search(shuffled, "  PASSPORT  ")

        assertEquals(
            listOf(8L, 7L, 6L, 5L, 4L, 3L, 2L),
            results.map { it.card.id }
        )
        assertEquals(SearchMatchType.EXACT_CARD_TITLE, results[0].matchType)
        assertEquals(SearchMatchType.PARTIAL_CARD_TITLE, results[1].matchType)
        assertEquals(SearchMatchType.EXACT_FIELD_LABEL, results[2].matchType)
        assertEquals(SearchMatchType.PARTIAL_FIELD_LABEL, results[3].matchType)
        assertEquals(SearchMatchType.FIELD_VALUE, results[4].matchType)
        assertEquals(SearchMatchType.OCR_TEXT, results[5].matchType)
        assertEquals(SearchMatchType.ATTACHMENT_FILENAME, results[6].matchType)
    }

    @Test
    fun multipleMatchingFieldsGroupIntoOneResultWithAdditionalMatchCount() {
        val multiMatchCard = sampleCard(
            id = 10L,
            title = "Internship Offer",
            category = VaultCategory.WORK,
            fields = listOf(
                VaultField(1L, "Company", "Example Technologies"),
                VaultField(2L, "Role", "Software Intern at Example"),
                VaultField(3L, "Extracted Text", "Offer from Example Technologies Inc.", CardFieldType.MULTILINE)
            )
        )

        val results = VaultSearchEngine.search(listOf(multiMatchCard), "example")
        assertEquals(1, results.size)
        val result = results.single()
        assertEquals(10L, result.card.id)
        assertEquals(2, result.additionalMatchCount)
        assertTrue(result.snippetHighlights.isNotEmpty())
    }

    @Test
    fun passwordValuesAreNeverMatchedOrExposedWhileTitlesAndLabelsRemainSearchable() {
        val passwordCard = sampleCard(
            id = 20L,
            title = "GitHub Login",
            category = VaultCategory.PASSWORDS,
            fields = listOf(
                VaultField(1L, "Username", "pratyush_dev"),
                VaultField(2L, "Master Secret", "UltraSecretPassword123!")
            )
        )

        // Searching the secret value itself must NOT match
        assertTrue(VaultSearchEngine.search(listOf(passwordCard), "UltraSecretPassword123!").isEmpty())
        assertTrue(VaultSearchEngine.search(listOf(passwordCard), "pratyush_dev").isEmpty())

        // Searching title or field label DOES match, and snippet never leaks secret values
        val byTitle = VaultSearchEngine.search(listOf(passwordCard), "GitHub")
        assertEquals(1, byTitle.size)
        assertFalse(byTitle[0].snippet.contains("UltraSecretPassword123!"))

        val byLabel = VaultSearchEngine.search(listOf(passwordCard), "Master Secret")
        assertEquals(1, byLabel.size)
        assertFalse(byLabel[0].snippet.contains("UltraSecretPassword123!"))
        assertTrue(byLabel[0].snippetHighlights.isEmpty())
    }

    @Test
    fun categoryFilterMultiWordAndSpecialCharactersWorkSafely() {
        val docCard = sampleCard(
            id = 1L,
            title = "Tax Return (2025-2026)",
            category = VaultCategory.DOCUMENTS,
            fields = listOf(VaultField(1L, "Email", "user+tax@example.com"))
        )
        val workCard = sampleCard(
            id = 2L,
            title = "Tax Return (Work)",
            category = VaultCategory.WORK,
            fields = listOf(VaultField(2L, "Office", "Building #4"))
        )

        val all = VaultSearchEngine.search(listOf(docCard, workCard), "tax return")
        assertEquals(2, all.size)

        val docsOnly = VaultSearchEngine.search(listOf(docCard, workCard), "tax return", VaultCategory.DOCUMENTS)
        assertEquals(listOf(1L), docsOnly.map { it.card.id })

        val specialChars = VaultSearchEngine.search(listOf(docCard, workCard), "user+tax@example.com")
        assertEquals(listOf(1L), specialChars.map { it.card.id })
    }

    @Test
    fun highlightRangesAndLongOcrSnippetsAreBoundedAndAccurate() {
        val longOcr = "Header ".repeat(20) + "Certificate awarded to Pratyush Kumar for excellence" + " Footer".repeat(20)
        val card = sampleCard(
            id = 99L,
            title = "Award",
            category = VaultCategory.CERTIFICATES,
            fields = listOf(VaultField(1L, "Extracted Text", longOcr, CardFieldType.MULTILINE))
        )

        val results = VaultSearchEngine.search(listOf(card), "Pratyush")
        assertEquals(1, results.size)
        val result = results.single()
        assertTrue(result.snippet.length <= 102)
        assertTrue(result.snippet.contains("Pratyush"))
        assertEquals(1, result.snippetHighlights.size)
        val hl = result.snippetHighlights.single()
        assertEquals("Pratyush", result.snippet.substring(hl.start, hl.endExclusive))
    }

    @Test
    fun largeSyntheticVaultSearchesQuickly() {
        val largeVault = List(1_000) { idx ->
            sampleCard(
                id = idx.toLong() + 1L,
                title = "Vault Record #$idx",
                category = VaultCategory.entries[idx % VaultCategory.entries.size],
                fields = listOf(
                    VaultField(idx * 2L + 1L, "Note", "General entry $idx"),
                    VaultField(
                        idx * 2L + 2L,
                        "Extracted Text",
                        if (idx == 777) "Unique target keyword NeedleInHaystack" else "Standard OCR content $idx",
                        CardFieldType.MULTILINE
                    )
                )
            )
        }

        val startNs = System.nanoTime()
        val results = VaultSearchEngine.search(largeVault, "NeedleInHaystack")
        val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L

        assertEquals(1, results.size)
        assertEquals(778L, results.single().card.id)
        assertTrue("Expected < 500ms, took ${elapsedMs}ms", elapsedMs < 500L)
    }
}
