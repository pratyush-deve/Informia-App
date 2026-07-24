package com.pratyush.infoapp.ui.updates

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UpdateRepository private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val latestUpdate = currentInformiaUpdate()
    private val _state = MutableStateFlow(preferences.readGateState())

    val state: StateFlow<UpdateGateState> = _state.asStateFlow()

    fun markCurrentVersionSeen() {
        val current = currentVersionInfo()
        preferences.edit()
            .putLong(KEY_LAST_SEEN_UPDATE_VERSION, current.versionCode)
            .putLong(KEY_LAST_KNOWN_APP_VERSION, current.versionCode)
            .applyAndRefresh()
    }

    private fun SharedPreferences.Editor.applyAndRefresh() {
        apply()
        _state.value = preferences.readGateState()
    }

    private fun SharedPreferences.readGateState(): UpdateGateState {
        val current = currentVersionInfo()
        val lastSeen = getLong(KEY_LAST_SEEN_UPDATE_VERSION, NO_VERSION_SEEN)
        val lastKnown = getLong(KEY_LAST_KNOWN_APP_VERSION, NO_VERSION_SEEN)
        val hasStoredVersion = lastSeen != NO_VERSION_SEEN || lastKnown != NO_VERSION_SEEN
        val isFirstLaunchAfterRealUpdate = !hasStoredVersion && current.isUpdateInstall
        val isStoredVersionUpgrade = hasStoredVersion && current.versionCode > lastKnown
        val hasUnseenUpdateContent = latestUpdate.versionCode <= current.versionCode &&
            latestUpdate.versionCode > lastSeen

        return UpdateGateState(
            currentVersion = current,
            latestUpdate = latestUpdate,
            lastSeenVersionCode = lastSeen,
            shouldShowAutomatically = FORCE_SHOW_UPDATES || hasUnseenUpdateContent &&
                (isFirstLaunchAfterRealUpdate || isStoredVersionUpgrade)
        )
    }

    private fun currentVersionInfo(): AppVersionInfo {
        val packageInfo = appContext.packageManager.getPackageInfo(appContext.packageName, 0)
        return AppVersionInfo(
            versionCode = PackageInfoCompat.getLongVersionCode(packageInfo),
            versionName = packageInfo.versionName.orEmpty(),
            firstInstallTime = packageInfo.firstInstallTime,
            lastUpdateTime = packageInfo.lastUpdateTime
        )
    }

    companion object {
        //toggle to enable onboarding screen
        //true to keep onboarding on always
        const val FORCE_SHOW_UPDATES = false

        private const val PREFS_NAME = "informia_update_onboarding"
        private const val KEY_LAST_SEEN_UPDATE_VERSION = "last_seen_update_version"
        private const val KEY_LAST_KNOWN_APP_VERSION = "last_known_app_version"
        private const val NO_VERSION_SEEN = -1L

        @Volatile
        private var instance: UpdateRepository? = null

        fun getInstance(context: Context): UpdateRepository {
            return instance ?: synchronized(this) {
                instance ?: UpdateRepository(context).also { instance = it }
            }
        }
    }
}

private fun currentInformiaUpdate(): UpdateVersion {
    return UpdateVersion(
        //for major updates change this manually
        versionCode = 10L,
        versionName = "2.1",
        title = "What's New in Informia",
        subtitle = "Organize your vault and enjoy a cleaner editing experience.",
        pages = listOf(
            UpdatePage(
                title = "Organize Cards Your Way",
                subtitle = "Arrange your vault exactly how you like.",
                icon = Icons.Default.Menu,
                accentColor = Color(0xFF7DD3FC),
                kind = UpdatePageKind.Welcome,
                features = listOf(
                    UpdateFeature(
                        title = "Drag & Drop",
                        description = "Simply drag and drop cards into your preferred order, then save your changes.",
                        icon = Icons.Default.Menu
                    ),
                    UpdateFeature(
                        title = "Persistent Arrangement",
                        description = "Your custom arrangement is remembered every time you open Informia.",
                        icon = Icons.Outlined.WorkspacePremium
                    )
                )
            ),
            UpdatePage(
                title = "A Better Create Card Experience",
                subtitle = "Creating cards is now cleaner and more intuitive.",
                icon = Icons.Outlined.WorkspacePremium,
                accentColor = Color(0xFFB794F4),
                kind = UpdatePageKind.Final,
                features = listOf(
                    UpdateFeature(
                        title = "Refreshed Interface",
                        description = "Material 3 style update for card fields and headers.",
                        icon = Icons.Outlined.Lock
                    ),
                    UpdateFeature(
                        title = "Improved Previews",
                        description = "Cleaner attachment preview layouts and aspect ratios.",
                        icon = Icons.Outlined.VisibilityOff
                    ),
                    UpdateFeature(
                        title = "PDF Previews",
                        description = "Improved PDF rendering for clearer previews.",
                        icon = Icons.Outlined.Timer
                    )
                )
            )
        )
    )
}
