package com.pratyush.infoapp

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.fragment.app.FragmentActivity
import com.pratyush.infoapp.data.settings.SettingsRepository
import com.pratyush.infoapp.di.VaultAppContainer
import com.pratyush.infoapp.ui.navigation.Routes
import com.pratyush.infoapp.ui.settings.AboutScreen
import com.pratyush.infoapp.ui.settings.AppLockOverlay
import com.pratyush.infoapp.ui.settings.PrivacyPreviewOverlay
import com.pratyush.infoapp.ui.settings.SettingsScreen
import com.pratyush.infoapp.ui.vault.reorder.ReorderScreen
import com.pratyush.infoapp.ui.settings.SettingsViewModel
import com.pratyush.infoapp.ui.theme.InfoAppTheme
import com.pratyush.infoapp.ui.updates.UpdateRepository
import com.pratyush.infoapp.ui.updates.UpdatesScreen
import com.pratyush.infoapp.ui.vault.CategoryScreen
import com.pratyush.infoapp.ui.vault.VaultCategory
import com.pratyush.infoapp.ui.vault.VaultScreen
import com.pratyush.infoapp.ui.vault.VaultViewModel
import com.pratyush.infoapp.ui.vault.editor.CardEditScreen
import com.pratyush.infoapp.ui.vault.search.SearchScreen

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#101826")),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#090B13"))
        )
        setContent {
            InfoAppTheme {
                val context = LocalContext.current
                val viewModel: VaultViewModel = viewModel(
                    factory = VaultViewModel.factory(
                        repository = VaultAppContainer.repository(context),
                        recentSearchRepository = VaultAppContainer.recentSearchRepository(context)
                    )
                )
                val settingsViewModel: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.factory(SettingsRepository.getInstance(context))
                )
                val updateRepository = remember(context) {
                    UpdateRepository.getInstance(context)
                }
                val navController = rememberNavController()
                val lifecycleOwner = LocalLifecycleOwner.current
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val recentActivities by viewModel.recentActivities.collectAsStateWithLifecycle()
                val editorState by viewModel.editorState.collectAsStateWithLifecycle()
                val lastSavedCategory by viewModel.lastSavedCategory.collectAsStateWithLifecycle()
                val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
                val updateGateState by updateRepository.state.collectAsStateWithLifecycle()
                var appLocked by rememberSaveable { mutableStateOf(false) }
                var privacyPreviewVisible by rememberSaveable { mutableStateOf(false) }
                var updatesVisible by rememberSaveable { mutableStateOf(false) }

                LaunchedEffect(settings.hideAppPreview) {
                    if (settings.hideAppPreview) {
                        window.setFlags(
                            WindowManager.LayoutParams.FLAG_SECURE,
                            WindowManager.LayoutParams.FLAG_SECURE
                        )
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        privacyPreviewVisible = false
                    }
                }

                LaunchedEffect(Unit) {
                    if (settingsViewModel.lockIfNeeded(System.currentTimeMillis())) {
                        appLocked = true
                    }
                }

                LaunchedEffect(updateGateState.shouldShowAutomatically) {
                    if (updateGateState.shouldShowAutomatically) {
                        updatesVisible = true
                    }
                }

                LaunchedEffect(settings.appLockEnabled, settings.hasAnyUnlockMethod) {
                    if (!settings.appLockEnabled || !settings.hasAnyUnlockMethod) {
                        appLocked = false
                    }
                }

                DisposableEffect(lifecycleOwner, settings.hideAppPreview) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_PAUSE -> {
                                if (settings.hideAppPreview) {
                                    privacyPreviewVisible = true
                                }
                            }
                            Lifecycle.Event.ON_RESUME -> {
                                privacyPreviewVisible = false
                            }
                            Lifecycle.Event.ON_STOP -> {
                                settingsViewModel.markBackgroundedAt(System.currentTimeMillis())
                            }
                            Lifecycle.Event.ON_START -> {
                                if (settingsViewModel.lockIfNeeded(System.currentTimeMillis())) {
                                    appLocked = true
                                }
                            }
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.VAULT,
                        modifier = Modifier.background(MaterialTheme.colorScheme.background)
                    ) {
                        composable(Routes.VAULT) {
                            LaunchedEffect(Unit) {
                                viewModel.dismissEditor()
                                viewModel.clearSearch()
                            }
                            VaultScreen(
                                uiState = uiState,
                                recentActivities = recentActivities,
                                onCreateCard = {
                                    viewModel.startCreateCard()
                                    navController.navigate(Routes.CARD_EDIT)
                                },
                                onEditCard = { card ->
                                    viewModel.startEditing(card)
                                    navController.navigate(Routes.cardEdit(card.id))
                                },
                                onDeleteCard = { card ->
                                    viewModel.deleteCard(card.id)
                                },
                                onOpenSettings = {
                                    navController.navigate(Routes.SETTINGS) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenSearch = {
                                    navController.navigate(Routes.SEARCH) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenCategory = { category ->
                                    navController.navigate(Routes.category(category.id)) {
                                        launchSingleTop = true
                                    }
                                },
                                lastSavedCategory = lastSavedCategory,
                                onConsumeLastSavedCategory = viewModel::consumeLastSavedCategory,
                                onRecordCopiedText = viewModel::recordCopiedText,
                                onRecordPdfOpened = viewModel::recordPdfOpened,
                                onRecordImageOpened = viewModel::recordImageOpened,
                                onRemoveRecentActivity = viewModel::removeRecentActivity,
                                onClearRecentActivities = viewModel::clearRecentActivities,
                                onCreateCardWithAttachments = { uriString, extractedText, suggestedTitle ->
                                    viewModel.startCreateCardWithAttachments(
                                        imageUri = uriString,
                                        extractedText = extractedText,
                                        suggestedTitle = suggestedTitle
                                    )
                                    navController.navigate(Routes.CARD_EDIT)
                                }
                            )
                        }

                        composable(Routes.SEARCH) {
                            val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                            val selectedSearchCategories by viewModel.selectedSearchCategories.collectAsStateWithLifecycle()
                            val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
                            val isSearchActive by viewModel.isSearchActive.collectAsStateWithLifecycle()
                            val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()

                            SearchScreen(
                                query = searchQuery,
                                selectedCategories = selectedSearchCategories,
                                results = searchResults,
                                isSearchActive = isSearchActive,
                                recentSearches = recentSearches,
                                onQueryChange = viewModel::updateSearchQuery,
                                onCategoryToggle = viewModel::toggleSearchCategory,
                                onSearchSubmit = viewModel::recordRecentSearch,
                                onRemoveRecentSearch = viewModel::removeRecentSearch,
                                onClearRecentSearches = viewModel::clearRecentSearches,
                                onBack = {
                                    viewModel.clearSearch()
                                    navController.popBackStack()
                                },
                                onResultClick = { result ->
                                    if (searchQuery.isNotBlank()) {
                                        viewModel.recordRecentSearch(searchQuery)
                                    }
                                    navController.navigate(
                                        Routes.category(
                                            categoryId = result.category.id,
                                            highlightCardId = result.card.id
                                        )
                                    )
                                }
                            )
                        }

                        composable(
                            route = Routes.CATEGORY + "/{categoryId}?highlightCardId={highlightCardId}",
                            arguments = listOf(
                                navArgument("categoryId") {
                                    type = NavType.StringType
                                },
                                navArgument("highlightCardId") {
                                    nullable = true
                                    defaultValue = null
                                    type = NavType.StringType
                                }
                            )
                        ) { backStackEntry ->
                            val categoryId = backStackEntry.arguments?.getString("categoryId")
                            val highlightCardId = backStackEntry.arguments?.getString("highlightCardId")?.toLongOrNull()
                            val category = VaultCategory.fromId(categoryId)
                            CategoryScreen(
                                category = category,
                                cards = uiState.cards,
                                highlightCardId = highlightCardId,
                                onBack = { navController.popBackStack() },
                                onCreateCard = {
                                    viewModel.startCreateCard(defaultCategory = category)
                                    navController.navigate(Routes.CARD_EDIT)
                                },
                                onEditCard = { card ->
                                    viewModel.startEditing(card)
                                    navController.navigate(Routes.cardEdit(card.id))
                                },
                                onDeleteCard = { card ->
                                    viewModel.deleteCard(card.id)
                                },
                                onRecordCopiedText = viewModel::recordCopiedText,
                                onRecordPdfOpened = viewModel::recordPdfOpened,
                                onRecordImageOpened = viewModel::recordImageOpened
                            )
                        }

                        composable(
                            route = Routes.CARD_EDIT + "?cardId={cardId}",
                            arguments = listOf(
                                androidx.navigation.navArgument("cardId") {
                                    nullable = true
                                    defaultValue = null
                                }
                            )
                        ) { backStackEntry ->
                            val cardId = backStackEntry.arguments?.getString("cardId")?.toLong()

                            LaunchedEffect(cardId) {
                                if (cardId != null && cardId != 0L) {
                                    viewModel.startEditingById(cardId)
                                } else if (editorState == null) {
                                    viewModel.startCreateCard()
                                }
                            }

                            val currentState = editorState
                            if (currentState != null) {
                                CardEditScreen(
                                    navController = navController,
                                    state = currentState,
                                    onSave = {
                                        viewModel.saveEditor {
                                            navController.popBackStack()
                                        }
                                    },
                                    onDismiss = {
                                        navController.popBackStack()
                                    },
                                    onTitleChange = viewModel::updateTitle,
                                    onGradientChange = viewModel::updateGradient,
                                    onCategoryChange = viewModel::updateCategory,
                                    onImageChange = viewModel::updateImage,
                                    onAddField = viewModel::addField,
                                    onRemoveField = viewModel::removeField,
                                    onFieldLabelChange = viewModel::updateFieldLabel,
                                    onFieldValueChange = viewModel::updateFieldValue,
                                    onFieldTypeChange = viewModel::updateFieldType
                                )
                            }
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                settings = settings,
                                onBack = { navController.popBackStack() },
                                onEnableAppLockWithPin = settingsViewModel::enableAppLockWithPin,
                                onConfigureAppLock = settingsViewModel::configureAppLock,
                                onAppLockEnabledChange = settingsViewModel::setAppLockEnabled,
                                onPinUnlockEnabledChange = settingsViewModel::setPinUnlockEnabled,
                                onBiometricUnlockEnabledChange = settingsViewModel::setBiometricUnlockEnabled,
                                onChangePin = settingsViewModel::changePin,
                                onVerifyPin = settingsViewModel::verifyPin,
                                onAutoLockTimerChange = settingsViewModel::setAutoLockTimer,
                                onHideAppPreviewChange = settingsViewModel::setHideAppPreview,
                                onOpenWhatsNew = {
                                    navController.navigate(Routes.UPDATES) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenAbout = {
                                    navController.navigate(Routes.ABOUT) {
                                        launchSingleTop = true
                                    }
                                },
                                onReorderCards = {
                                    navController.navigate(Routes.REORDER)
                                }
                            )
                        }

                        composable(Routes.REORDER) {
                            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                            ReorderScreen(
                                cards = uiState.cards,
                                onSave = { orderedIds ->
                                    viewModel.saveCardOrder(orderedIds)
                                    navController.popBackStack()
                                },
                                onCancel = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(Routes.ABOUT) {
                            AboutScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.UPDATES) {
                            UpdatesScreen(
                                updateVersion = updateGateState.latestUpdate,
                                showBackButton = true,
                                onBack = { navController.popBackStack() },
                                onComplete = {
                                    updateRepository.markCurrentVersionSeen()
                                    navController.popBackStack()
                                }
                            )
                        }
                    }

                    if (updatesVisible) {
                        UpdatesScreen(
                            updateVersion = updateGateState.latestUpdate,
                            onComplete = {
                                updateRepository.markCurrentVersionSeen()
                                updatesVisible = false
                            }
                        )
                    }

                    if (appLocked) {
                        AppLockOverlay(
                            settings = settings,
                            onVerifyPin = settingsViewModel::verifyPin,
                            onUnlocked = { appLocked = false }
                        )
                    }

                    PrivacyPreviewOverlay(
                        visible = privacyPreviewVisible
                    )
                }
            }
        }
    }
}
