package com.pratyush.infoapp.ui.vault.search

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray

object RecentSearchRules {
    const val MAX_RECENT_SEARCHES = 4

    fun addQuery(current: List<String>, rawQuery: String): List<String> {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return current

        val deduplicated = current.filterNot { it.equals(trimmed, ignoreCase = true) }
        return (listOf(trimmed) + deduplicated).take(MAX_RECENT_SEARCHES)
    }

    fun removeQuery(current: List<String>, queryToRemove: String): List<String> {
        return current.filterNot { it.equals(queryToRemove, ignoreCase = true) }
    }

    fun normalizeList(items: List<String>): List<String> {
        val result = mutableListOf<String>()
        for (item in items) {
            val trimmed = item.trim()
            if (trimmed.isNotEmpty() && result.none { it.equals(trimmed, ignoreCase = true) }) {
                result.add(trimmed)
                if (result.size >= MAX_RECENT_SEARCHES) break
            }
        }
        return result
    }
}

interface RecentSearchStorage {
    fun load(): List<String>
    fun save(queries: List<String>)
    fun clear()
}

class InMemoryRecentSearchStorage(
    initial: List<String> = emptyList()
) : RecentSearchStorage {
    private var items: List<String> = RecentSearchRules.normalizeList(initial)

    override fun load(): List<String> = items

    override fun save(queries: List<String>) {
        items = RecentSearchRules.normalizeList(queries)
    }

    override fun clear() {
        items = emptyList()
    }
}

class SharedPrefsRecentSearchStorage(context: Context) : RecentSearchStorage {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    override fun load(): List<String> {
        val raw = prefs.getString(KEY_QUERIES_JSON, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val value = array.optString(i, "")
                    if (value.isNotBlank()) add(value)
                }
            }
        }.getOrDefault(emptyList())
    }

    override fun save(queries: List<String>) {
        val array = JSONArray()
        queries.forEach { array.put(it) }
        prefs.edit().putString(KEY_QUERIES_JSON, array.toString()).apply()
    }

    override fun clear() {
        prefs.edit().remove(KEY_QUERIES_JSON).apply()
    }

    private companion object {
        const val PREFS_NAME = "informia_recent_searches"
        const val KEY_QUERIES_JSON = "queries_json"
    }
}

class RecentSearchRepository(
    private val storage: RecentSearchStorage
) {
    private val _recentSearches = MutableStateFlow(RecentSearchRules.normalizeList(storage.load()))
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    fun recordQuery(rawQuery: String) {
        val updated = RecentSearchRules.addQuery(_recentSearches.value, rawQuery)
        if (updated != _recentSearches.value) {
            _recentSearches.value = updated
            storage.save(updated)
        }
    }

    fun removeQuery(query: String) {
        val updated = RecentSearchRules.removeQuery(_recentSearches.value, query)
        if (updated != _recentSearches.value) {
            _recentSearches.value = updated
            storage.save(updated)
        }
    }

    fun clearAll() {
        if (_recentSearches.value.isNotEmpty()) {
            _recentSearches.value = emptyList()
            storage.clear()
        }
    }
}
