package com.pratyush.infoapp.ui.navigation

object Routes {
    const val VAULT = "vault"
    const val CARD_EDIT = "card_edit"
    const val SETTINGS = "settings"
    const val ABOUT = "settings/about"
    const val UPDATES = "settings/updates"
    const val REORDER = "reorder"
    const val CATEGORY = "category"

    fun category(categoryId: String): String = "$CATEGORY/$categoryId"
    
    fun cardEdit(cardId: Long? = null): String {
        return if (cardId != null && cardId != 0L) {
            "$CARD_EDIT?cardId=$cardId"
        } else {
            CARD_EDIT
        }
    }
}
