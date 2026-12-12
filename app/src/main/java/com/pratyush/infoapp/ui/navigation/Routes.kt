package com.pratyush.infoapp.ui.navigation

object Routes {
    const val VAULT = "vault"
    const val CARD_EDIT = "card_edit"
    const val SETTINGS = "settings"
    const val ABOUT = "settings/about"
    const val UPDATES = "settings/updates"
    const val REORDER = "reorder"
    const val CATEGORY = "category"
    const val SEARCH = "search"

    fun category(categoryId: String, highlightCardId: Long? = null): String {
        return if (highlightCardId != null && highlightCardId != 0L) {
            "$CATEGORY/$categoryId?highlightCardId=$highlightCardId"
        } else {
            "$CATEGORY/$categoryId"
        }
    }
    
    fun cardEdit(cardId: Long? = null): String {
        return if (cardId != null && cardId != 0L) {
            "$CARD_EDIT?cardId=$cardId"
        } else {
            CARD_EDIT
        }
    }
}
