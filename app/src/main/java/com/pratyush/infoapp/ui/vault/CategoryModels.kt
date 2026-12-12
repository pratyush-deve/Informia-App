package com.pratyush.infoapp.ui.vault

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.pratyush.infoapp.data.local.CardType
import com.pratyush.infoapp.data.local.VaultCard

/**
 * Single authoritative category system across Informia:
 * Home carousel, category screens, counts, and Create/Edit assignment.
 */
enum class VaultCategory(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val gradientStart: Color,
    val gradientEnd: Color,
    val glowColor: Color,
    val emptyMessage: String
) {
    DOCUMENTS(
        id = "documents",
        title = "Documents",
        icon = Icons.Rounded.Folder,
        gradientStart = Color(0xFF6B2CF5),
        gradientEnd = Color(0xFF3E149C),
        glowColor = Color(0xFF9F6BFF),
        emptyMessage = "No document cards saved yet. Tap + to add one."
    ),
    IDS(
        id = "ids",
        title = "IDs",
        icon = Icons.Rounded.Badge,
        gradientStart = Color(0xFF2563EB),
        gradientEnd = Color(0xFF1E3A8A),
        glowColor = Color(0xFF60A5FA),
        emptyMessage = "No ID cards saved yet. Tap + to add one."
    ),
    CONTACT(
        id = "contact",
        title = "Contact",
        icon = Icons.Rounded.ContactPhone,
        gradientStart = Color(0xFF10B981),
        gradientEnd = Color(0xFF065F46),
        glowColor = Color(0xFF34D399),
        emptyMessage = "No contact cards saved yet. Tap + to add one."
    ),
    ADDRESS(
        id = "address",
        title = "Address",
        icon = Icons.Rounded.LocationOn,
        gradientStart = Color(0xFF06B6D4),
        gradientEnd = Color(0xFF155E75),
        glowColor = Color(0xFF22D3EE),
        emptyMessage = "No address cards saved yet. Tap + to add one."
    ),
    CERTIFICATES(
        id = "certificates",
        title = "Certificates",
        icon = Icons.Rounded.WorkspacePremium,
        gradientStart = Color(0xFFF59E0B),
        gradientEnd = Color(0xFF92400E),
        glowColor = Color(0xFFFBBF24),
        emptyMessage = "No certificate cards saved yet. Tap + to add one."
    ),
    ARTICLES(
        id = "articles",
        title = "Articles",
        icon = Icons.Rounded.Newspaper,
        gradientStart = Color(0xFF8B5CF6),
        gradientEnd = Color(0xFF4C1D95),
        glowColor = Color(0xFFC4B5FD),
        emptyMessage = "No article cards saved yet. Tap + to add one."
    ),
    OTHERS(
        id = "others",
        title = "Others",
        icon = Icons.Rounded.GridView,
        gradientStart = Color(0xFF6366F1),
        gradientEnd = Color(0xFF312E81),
        glowColor = Color(0xFFA5B4FC),
        emptyMessage = "No other cards saved yet. Tap + to add one."
    ),
    WORK(
        id = "work",
        title = "Work",
        icon = Icons.Rounded.Work,
        gradientStart = Color(0xFFEC4899),
        gradientEnd = Color(0xFF831843),
        glowColor = Color(0xFFF472B6),
        emptyMessage = "No work cards saved yet. Tap + to add one."
    ),
    PASSWORDS(
        id = "passwords",
        title = "Passwords",
        icon = Icons.Rounded.Key,
        gradientStart = Color(0xFFF43F5E),
        gradientEnd = Color(0xFF881337),
        glowColor = Color(0xFFFB7185),
        emptyMessage = "No password cards saved yet. Tap + to add one."
    );

    companion object {
        fun fromId(id: String?): VaultCategory {
            return entries.firstOrNull { it.id == id } ?: OTHERS
        }
    }
}

/**
 * Resolves the authoritative [VaultCategory] for a [VaultCard].
 * Uses the explicitly persisted [VaultCard.category] when present, falling back
 * deterministically to legacy [CardType] only when no category was assigned.
 * Never infers membership from titles or field contents.
 */
fun VaultCard.toVaultCategory(): VaultCategory {
    if (!category.isNullOrBlank()) {
        return VaultCategory.fromId(category)
    }
    return when (type) {
        CardType.PROFILE -> VaultCategory.IDS
        CardType.CONTACT -> VaultCategory.CONTACT
        CardType.ADDRESS -> VaultCategory.ADDRESS
        CardType.VEHICLE -> VaultCategory.OTHERS
        CardType.DOCUMENT -> VaultCategory.DOCUMENTS
        CardType.CERTIFICATE -> VaultCategory.CERTIFICATES
        CardType.CUSTOM -> VaultCategory.OTHERS
    }
}

/**
 * Computes the shortest circular step delta from [currentIndex] to [targetIndex]
 * in a ring of size [count].
 */
internal fun circularShortestDelta(currentIndex: Int, targetIndex: Int, count: Int): Int {
    if (count <= 0) return 0
    var delta = (targetIndex - currentIndex) % count
    if (delta > count / 2) delta -= count
    if (delta < -count / 2) delta += count
    return delta
}
