package com.pratyush.infoapp

import com.pratyush.infoapp.ui.vault.search.InMemoryRecentSearchStorage
import com.pratyush.infoapp.ui.vault.search.RecentSearchRepository
import com.pratyush.infoapp.ui.vault.search.RecentSearchRules
import org.junit.Assert.assertEquals
import org.junit.Test

class RecentSearchStoreTest {

    @Test
    fun `recordQuery trims whitespace and ignores blank queries`() {
        val repo = RecentSearchRepository(InMemoryRecentSearchStorage())

        repo.recordQuery("   ")
        repo.recordQuery("")
        assertEquals(emptyList<String>(), repo.recentSearches.value)

        repo.recordQuery("  Passport  ")
        assertEquals(listOf("Passport"), repo.recentSearches.value)
    }

    @Test
    fun `recordQuery caps at 4 unique entries with newest first`() {
        val repo = RecentSearchRepository(InMemoryRecentSearchStorage())

        repo.recordQuery("First")
        repo.recordQuery("Second")
        repo.recordQuery("Third")
        repo.recordQuery("Fourth")
        repo.recordQuery("Fifth")

        assertEquals(RecentSearchRules.MAX_RECENT_SEARCHES, repo.recentSearches.value.size)
        assertEquals(listOf("Fifth", "Fourth", "Third", "Second"), repo.recentSearches.value)
    }

    @Test
    fun `recordQuery moves case-insensitive duplicate to top preserving latest formatting`() {
        val repo = RecentSearchRepository(InMemoryRecentSearchStorage())

        repo.recordQuery("passport")
        repo.recordQuery("Aadhaar")
        repo.recordQuery("PAN Card")
        repo.recordQuery("PASSPORT")

        assertEquals(listOf("PASSPORT", "PAN Card", "Aadhaar"), repo.recentSearches.value)
    }

    @Test
    fun `removeQuery removes matching entry case-insensitively`() {
        val repo = RecentSearchRepository(InMemoryRecentSearchStorage())

        repo.recordQuery("Passport")
        repo.recordQuery("Insurance")
        repo.removeQuery("passport")

        assertEquals(listOf("Insurance"), repo.recentSearches.value)
    }

    @Test
    fun `clearAll removes all entries and persists across repository restarts`() {
        val storage = InMemoryRecentSearchStorage()
        val firstRepo = RecentSearchRepository(storage)

        firstRepo.recordQuery("Visa")
        firstRepo.recordQuery("Tax ID")

        val restoredRepo = RecentSearchRepository(storage)
        assertEquals(listOf("Tax ID", "Visa"), restoredRepo.recentSearches.value)

        restoredRepo.clearAll()
        assertEquals(emptyList<String>(), restoredRepo.recentSearches.value)

        val afterClearRepo = RecentSearchRepository(storage)
        assertEquals(emptyList<String>(), afterClearRepo.recentSearches.value)
    }
}
