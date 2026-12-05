package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.HomeMarketplaceScreen
import com.example.ui.screens.MyThemesScreen
import com.example.ui.screens.SoundStudioScreen
import com.example.ui.screens.ThemeStudioScreen
import com.example.ui.theme.AestheticKeysTheme
import com.example.viewmodel.AestheticKeysViewModel
import kotlinx.coroutines.launch

const val ROUTE_DISCOVER = "discover"
const val ROUTE_STUDIO = "studio"
const val ROUTE_SOUNDS = "sounds"
const val ROUTE_MY_THEMES = "my_themes"

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val NAV_DESTINATIONS = listOf(
    NavDestination(ROUTE_DISCOVER, "Discover", Icons.Filled.Explore, Icons.Outlined.Explore),
    NavDestination(ROUTE_STUDIO, "Studio", Icons.Filled.Palette, Icons.Outlined.Palette),
    NavDestination(ROUTE_SOUNDS, "Sounds", Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq),
    NavDestination(ROUTE_MY_THEMES, "My Themes", Icons.Filled.CollectionsBookmark, Icons.Outlined.CollectionsBookmark),
)

@Composable
fun AestheticKeysApp(viewModel: AestheticKeysViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val studioDraft by viewModel.studioDraft.collectAsStateWithLifecycle()
    val selectedKeyId by viewModel.selectedStudioKeyId.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_DISCOVER
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun showMessage(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    AestheticKeysTheme(darkTheme = uiState.darkModeEnabled) {
        val canvasBrush = Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.6f),
                MaterialTheme.colorScheme.background,
            ),
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(canvasBrush),
        ) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            tonalElevation = 3.dp,
                            modifier = Modifier.testTag("bottom_navigation_bar"),
                        ) {
                            NAV_DESTINATIONS.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${dest.route}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            modifier = Modifier.statusBarsPadding(),
                        ) {
                            NAV_DESTINATIONS.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                        )
                                    },
                                    label = { Text(dest.label) },
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_DISCOVER,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp),
                        ) {
                            composable(ROUTE_DISCOVER) {
                                HomeMarketplaceScreen(
                                    uiState = uiState,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onSelectCategory = viewModel::selectCategory,
                                    onApplyTheme = viewModel::applyTheme,
                                    onCustomizeTheme = { theme ->
                                        viewModel.openThemeInStudio(theme)
                                        navigateToTab(ROUTE_STUDIO)
                                    },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onCreateNewTheme = {
                                        viewModel.startNewThemeFromScratch()
                                        navigateToTab(ROUTE_STUDIO)
                                    },
                                    onOpenSoundStudio = { navigateToTab(ROUTE_SOUNDS) },
                                    onToggleDarkMode = viewModel::toggleDarkMode,
                                    onKeyFeedback = viewModel::playKeyFeedback,
                                )
                            }

                            composable(ROUTE_STUDIO) {
                                ThemeStudioScreen(
                                    draft = studioDraft,
                                    selectedKeyId = selectedKeyId,
                                    onSelectKeyId = viewModel::selectStudioKey,
                                    onUpdateDraft = viewModel::updateStudioDraft,
                                    onSaveAndApply = { viewModel.saveStudioDraft(applyImmediately = true) },
                                    onNewFromScratch = viewModel::startNewThemeFromScratch,
                                    onDuplicate = {
                                        viewModel.duplicateTheme(studioDraft, openInStudio = true)
                                    },
                                    onExportJson = { viewModel.exportThemeJson(studioDraft) },
                                    onImportJson = { raw -> viewModel.importThemeJson(raw) },
                                    onKeyFeedback = viewModel::playKeyFeedback,
                                    onOpenSoundStudio = { navigateToTab(ROUTE_SOUNDS) },
                                    onShowMessage = ::showMessage,
                                )
                            }

                            composable(ROUTE_SOUNDS) {
                                SoundStudioScreen(
                                    activeTheme = uiState.activeTheme,
                                    soundConfig = uiState.soundConfig,
                                    onUpdateSoundConfig = viewModel::updateSoundConfig,
                                    onKeyFeedback = viewModel::playKeyFeedback,
                                    onPreviewProfile = viewModel::previewSoundProfile,
                                    onPreviewHaptic = viewModel::previewHaptic,
                                    onShowMessage = ::showMessage,
                                )
                            }

                            composable(ROUTE_MY_THEMES) {
                                MyThemesScreen(
                                    uiState = uiState,
                                    onApplyTheme = viewModel::applyTheme,
                                    onEditTheme = { theme ->
                                        viewModel.openThemeInStudio(theme)
                                        navigateToTab(ROUTE_STUDIO)
                                    },
                                    onDuplicateTheme = { theme ->
                                        viewModel.duplicateTheme(theme, openInStudio = false)
                                    },
                                    onDeleteTheme = viewModel::deleteTheme,
                                    onCreateFromScratch = {
                                        viewModel.startNewThemeFromScratch()
                                        navigateToTab(ROUTE_STUDIO)
                                    },
                                    onExportThemeJson = viewModel::exportThemeJson,
                                    onImportThemeJson = { raw -> viewModel.importThemeJson(raw) },
                                    onShowMessage = ::showMessage,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
