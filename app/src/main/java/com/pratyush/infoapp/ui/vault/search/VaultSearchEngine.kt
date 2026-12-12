package com.pratyush.infoapp.ui.vault.search

import com.pratyush.infoapp.data.local.VaultCard
import com.pratyush.infoapp.data.local.VaultField
import com.pratyush.infoapp.ui.vault.VaultCategory
import com.pratyush.infoapp.ui.vault.toVaultCategory

enum class SearchMatchType(val baseScore: Int) {
    EXACT_CARD_TITLE(800),
    PARTIAL_CARD_TITLE(700),
    EXACT_FIELD_LABEL(600),
    PARTIAL_FIELD_LABEL(500),
    FIELD_VALUE(400),
    OCR_TEXT(300),
    ATTACHMENT_FILENAME(200),
    CATEGORY_NAME(100)
}

data class TextHighlightRange(
    val start: Int,
    val endExclusive: Int
)

data class VaultSearchResult(
    val card: VaultCard,
    val category: VaultCategory,
    val bestField: VaultField?,
    val matchLabel: String?,
    val snippet: String,
    val matchType: SearchMatchType,
    val score: Int,
    val additionalMatchCount: Int,
    val titleHighlights: List<TextHighlightRange>,
    val snippetHighlights: List<TextHighlightRange>
)

private data class CandidateMatch(
    val type: SearchMatchType,
    val score: Int,
    val field: VaultField?,
    val matchLabel: String?,
    val snippet: String
)

object VaultSearchEngine {

    private val WHITESPACE_REGEX = Regex("\\s+")
    private const val MAX_SNIPPET_LENGTH = 96

    fun search(
        cards: List<VaultCard>,
        query: String,
        selectedCategory: VaultCategory? = null
    ): List<VaultSearchResult> {
        val normalizedQuery = query.trim().replace(WHITESPACE_REGEX, " ")
        if (normalizedQuery.isBlank()) return emptyList()

        val tokens = normalizedQuery.split(" ").filter { it.isNotBlank() }
        if (tokens.isEmpty()) return emptyList()

        val results = ArrayList<VaultSearchResult>(cards.size.coerceAtMost(32))

        for (card in cards) {
            val category = card.toVaultCategory()
            if (selectedCategory != null && category != selectedCategory) continue

            val result = evaluateCard(
                card = card,
                category = category,
                normalizedQuery = normalizedQuery,
                tokens = tokens
            )
            if (result != null) {
                results.add(result)
            }
        }

        results.sortWith(
            compareByDescending<VaultSearchResult> { it.score }
                .thenBy { it.card.position }
                .thenBy { it.card.id }
        )
        return results
    }

    private fun evaluateCard(
        card: VaultCard,
        category: VaultCategory,
        normalizedQuery: String,
        tokens: List<String>
    ): VaultSearchResult? {
        val isPasswordCard = category == VaultCategory.PASSWORDS
        val candidates = ArrayList<CandidateMatch>()
        var distinctMatchedElements = 0

        // 1 & 2. Card Title
        val titleTrimmed = card.title.trim()
        if (titleTrimmed.equals(normalizedQuery, ignoreCase = true)) {
            distinctMatchedElements++
            candidates.add(
                CandidateMatch(
                    type = SearchMatchType.EXACT_CARD_TITLE,
                    score = SearchMatchType.EXACT_CARD_TITLE.baseScore + 50,
                    field = null,
                    matchLabel = null,
                    snippet = buildCategoryFallbackSnippet(card, category, isPasswordCard)
                )
            )
        } else if (containsAllTokens(titleTrimmed, tokens)) {
            distinctMatchedElements++
            val phraseBonus = if (titleTrimmed.contains(normalizedQuery, ignoreCase = true)) 25 else 0
            candidates.add(
                CandidateMatch(
                    type = SearchMatchType.PARTIAL_CARD_TITLE,
                    score = SearchMatchType.PARTIAL_CARD_TITLE.baseScore + phraseBonus,
                    field = null,
                    matchLabel = null,
                    snippet = buildCategoryFallbackSnippet(card, category, isPasswordCard)
                )
            )
        }

        // 3, 4, 5, 6. Custom Fields & OCR
        for (field in card.fields) {
            var fieldMatched = false
            val labelTrimmed = field.label.trim()
            val isOcrField = labelTrimmed.equals("Extracted Text", ignoreCase = true)

            if (labelTrimmed.equals(normalizedQuery, ignoreCase = true)) {
                fieldMatched = true
                candidates.add(
                    CandidateMatch(
                        type = SearchMatchType.EXACT_FIELD_LABEL,
                        score = SearchMatchType.EXACT_FIELD_LABEL.baseScore + 40,
                        field = field,
                        matchLabel = field.label,
                        snippet = if (isPasswordCard) {
                            "${field.label}: ••••••••"
                        } else {
                            buildFieldSnippet(field, normalizedQuery, tokens)
                        }
                    )
                )
            } else if (containsAllTokens(labelTrimmed, tokens)) {
                fieldMatched = true
                val phraseBonus = if (labelTrimmed.contains(normalizedQuery, ignoreCase = true)) 20 else 0
                candidates.add(
                    CandidateMatch(
                        type = SearchMatchType.PARTIAL_FIELD_LABEL,
                        score = SearchMatchType.PARTIAL_FIELD_LABEL.baseScore + phraseBonus,
                        field = field,
                        matchLabel = field.label,
                        snippet = if (isPasswordCard) {
                            "${field.label}: ••••••••"
                        } else {
                            buildFieldSnippet(field, normalizedQuery, tokens)
                        }
                    )
                )
            }

            // Password field values are intentionally excluded from matching & snippets
            if (!isPasswordCard && field.value.isNotBlank() && containsAllTokens(field.value, tokens)) {
                fieldMatched = true
                val matchType = if (isOcrField) SearchMatchType.OCR_TEXT else SearchMatchType.FIELD_VALUE
                val phraseBonus = if (field.value.contains(normalizedQuery, ignoreCase = true)) 20 else 0
                candidates.add(
                    CandidateMatch(
                        type = matchType,
                        score = matchType.baseScore + phraseBonus,
                        field = field,
                        matchLabel = field.label.ifBlank { null },
                        snippet = buildFieldSnippet(field, normalizedQuery, tokens)
                    )
                )
            }

            if (fieldMatched) {
                distinctMatchedElements++
            }
        }

        // 7. Persisted Attachment Filenames (never raw UUID paths)
        val attachmentNames = card.attachmentNames
        if (!attachmentNames.isNullOrBlank() && containsAllTokens(attachmentNames, tokens)) {
            distinctMatchedElements++
            val phraseBonus = if (attachmentNames.contains(normalizedQuery, ignoreCase = true)) 15 else 0
            candidates.add(
                CandidateMatch(
                    type = SearchMatchType.ATTACHMENT_FILENAME,
                    score = SearchMatchType.ATTACHMENT_FILENAME.baseScore + phraseBonus,
                    field = null,
                    matchLabel = "Attachment",
                    snippet = buildWindowedSnippet("Attachment: $attachmentNames", normalizedQuery, tokens)
                )
            )
        }

        // 8. Category Name / ID
        if (containsAllTokens(category.title, tokens) || containsAllTokens(category.id, tokens)) {
            distinctMatchedElements++
            candidates.add(
                CandidateMatch(
                    type = SearchMatchType.CATEGORY_NAME,
                    score = SearchMatchType.CATEGORY_NAME.baseScore,
                    field = null,
                    matchLabel = category.title,
                    snippet = buildCategoryFallbackSnippet(card, category, isPasswordCard)
                )
            )
        }

        if (candidates.isEmpty()) {
            // Support cross-field multi-word queries (e.g. "passport india" across title + field)
            val crossSurface = buildCrossCardSurface(card, category, isPasswordCard)
            if (tokens.size > 1 && containsAllTokens(crossSurface, tokens)) {
                val fallbackField = if (isPasswordCard) null else card.fields.firstOrNull { field ->
                    tokens.any { token ->
                        field.label.contains(token, ignoreCase = true) ||
                            field.value.contains(token, ignoreCase = true)
                    }
                }
                val snippet = if (fallbackField != null) {
                    buildFieldSnippet(fallbackField, normalizedQuery, tokens)
                } else {
                    buildCategoryFallbackSnippet(card, category, isPasswordCard)
                }
                return VaultSearchResult(
                    card = card,
                    category = category,
                    bestField = fallbackField,
                    matchLabel = fallbackField?.label ?: category.title,
                    snippet = snippet,
                    matchType = SearchMatchType.FIELD_VALUE,
                    score = SearchMatchType.FIELD_VALUE.baseScore - 50,
                    additionalMatchCount = 0,
                    titleHighlights = findHighlightRanges(card.title, tokens),
                    snippetHighlights = if (isPasswordCard) emptyList() else findHighlightRanges(snippet, tokens)
                )
            }
            return null
        }

        val best = candidates.maxBy { it.score }
        val additionalMatches = (distinctMatchedElements - 1).coerceAtLeast(0)

        return VaultSearchResult(
            card = card,
            category = category,
            bestField = best.field,
            matchLabel = best.matchLabel,
            snippet = best.snippet,
            matchType = best.type,
            score = best.score,
            additionalMatchCount = additionalMatches,
            titleHighlights = findHighlightRanges(card.title, tokens),
            snippetHighlights = if (isPasswordCard) emptyList() else findHighlightRanges(best.snippet, tokens)
        )
    }

    private fun buildCrossCardSurface(
        card: VaultCard,
        category: VaultCategory,
        isPasswordCard: Boolean
    ): String {
        return buildString {
            append(card.title)
            append(' ')
            append(category.title)
            if (!card.attachmentNames.isNullOrBlank()) {
                append(' ')
                append(card.attachmentNames)
            }
            for (field in card.fields) {
                append(' ')
                append(field.label)
                if (!isPasswordCard) {
                    append(' ')
                    append(field.value)
                }
            }
        }
    }

    private fun buildCategoryFallbackSnippet(
        card: VaultCard,
        category: VaultCategory,
        isPasswordCard: Boolean
    ): String {
        if (isPasswordCard) {
            val fieldCount = card.fields.size
            return if (fieldCount == 0) category.title else "$fieldCount protected ${if (fieldCount == 1) "field" else "fields"}"
        }
        val firstPopulated = card.fields.firstOrNull { it.value.isNotBlank() }
        if (firstPopulated != null) {
            val cleanVal = firstPopulated.value.trim().replace(WHITESPACE_REGEX, " ")
            val prefix = if (firstPopulated.label.isNotBlank()) "${firstPopulated.label}: " else ""
            return truncateText("$prefix$cleanVal", MAX_SNIPPET_LENGTH)
        }
        return category.title
    }

    private fun buildFieldSnippet(
        field: VaultField,
        normalizedQuery: String,
        tokens: List<String>
    ): String {
        val cleanValue = field.value.trim().replace(WHITESPACE_REGEX, " ")
        if (cleanValue.isBlank()) {
            return field.label.ifBlank { "Empty field" }
        }
        val windowed = buildWindowedSnippet(cleanValue, normalizedQuery, tokens)
        return if (field.label.isNotBlank() && !field.label.equals("Extracted Text", ignoreCase = true)) {
            truncateText("${field.label}: $windowed", MAX_SNIPPET_LENGTH)
        } else {
            windowed
        }
    }

    private fun buildWindowedSnippet(
        text: String,
        normalizedQuery: String,
        tokens: List<String>
    ): String {
        val clean = text.trim().replace(WHITESPACE_REGEX, " ")
        if (clean.length <= MAX_SNIPPET_LENGTH) return clean

        var matchIdx = clean.indexOf(normalizedQuery, ignoreCase = true)
        if (matchIdx == -1) {
            matchIdx = tokens
                .map { clean.indexOf(it, ignoreCase = true) }
                .filter { it >= 0 }
                .minOrNull() ?: 0
        }

        val halfWindow = MAX_SNIPPET_LENGTH / 2
        val start = (matchIdx - halfWindow).coerceAtLeast(0)
        val end = (start + MAX_SNIPPET_LENGTH).coerceAtMost(clean.length)
        val adjustedStart = if (end == clean.length) (end - MAX_SNIPPET_LENGTH).coerceAtLeast(0) else start

        return buildString {
            if (adjustedStart > 0) append("...")
            append(clean.substring(adjustedStart, end))
            if (end < clean.length) append("...")
        }
    }

    private fun truncateText(text: String, maxLen: Int): String {
        return if (text.length <= maxLen) text else text.take(maxLen - 3) + "..."
    }

    private fun containsAllTokens(haystack: String, tokens: List<String>): Boolean {
        if (haystack.isBlank()) return false
        return tokens.all { token -> haystack.contains(token, ignoreCase = true) }
    }

    internal fun findHighlightRanges(text: String, tokens: List<String>): List<TextHighlightRange> {
        if (text.isEmpty() || tokens.isEmpty()) return emptyList()
        val rawRanges = ArrayList<TextHighlightRange>()
        for (token in tokens) {
            if (token.isEmpty()) continue
            var startIndex = 0
            while (startIndex < text.length) {
                val found = text.indexOf(token, startIndex = startIndex, ignoreCase = true)
                if (found == -1) break
                rawRanges.add(TextHighlightRange(found, found + token.length))
                startIndex = found + token.length
            }
        }
        if (rawRanges.isEmpty()) return emptyList()
        rawRanges.sortBy { it.start }

        val merged = ArrayList<TextHighlightRange>(rawRanges.size)
        var current = rawRanges[0]
        for (i in 1 until rawRanges.size) {
            val next = rawRanges[i]
            if (next.start <= current.endExclusive) {
                current = TextHighlightRange(current.start, maxOf(current.endExclusive, next.endExclusive))
            } else {
                merged.add(current)
                current = next
            }
        }
        merged.add(current)
        return merged
    }
}
