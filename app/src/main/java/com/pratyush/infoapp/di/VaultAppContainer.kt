package com.pratyush.infoapp.di

import android.content.Context
import com.pratyush.infoapp.data.VaultRepository
import com.pratyush.infoapp.data.local.VaultDatabase
import com.pratyush.infoapp.ui.vault.search.RecentSearchRepository
import com.pratyush.infoapp.ui.vault.search.SharedPrefsRecentSearchStorage

object VaultAppContainer {
    fun repository(context: Context): VaultRepository {
        return VaultRepository(
            dao = VaultDatabase.getInstance(context).vaultDao(),
            context = context.applicationContext
        )
    }

    fun recentSearchRepository(context: Context): RecentSearchRepository {
        return RecentSearchRepository(
            storage = SharedPrefsRecentSearchStorage(context.applicationContext)
        )
    }
}
