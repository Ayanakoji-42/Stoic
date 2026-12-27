package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.EditorialDivider
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.screens.LessonDetailSheet
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MyWisdomScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.viewmodel.StoicUiState
import com.example.ui.viewmodel.StoicViewModel

@Composable
fun StoicAppShell(
    viewModel: StoicViewModel,
    uiState: StoicUiState,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: StoicDestination.TODAY.route

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.onClearSnackbar()
        }
    }

    val onNavigate: (StoicDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            uiState.miniPlayerModel?.let { playerModel ->
                                MiniAudioPlayerBar(
                                    model = playerModel,
                                    onTogglePlay = viewModel::onToggleMiniPlayer,
                                    onDismiss = viewModel::onDismissMiniPlayer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                            EditorialDivider()
                            StoicBottomBar(
                                currentRoute = currentRoute,
                                onNavigate = onNavigate
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        StoicNavigationRail(
                            currentRoute = currentRoute,
                            onNavigate = onNavigate,
                            modifier = Modifier.fillMaxHeight()
                        )
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        StoicNavHost(
                            navController = navController,
                            viewModel = viewModel,
                            uiState = uiState,
                            modifier = Modifier.weight(1f)
                        )
                        if (useRail) {
                            uiState.miniPlayerModel?.let { playerModel ->
                                MiniAudioPlayerBar(
                                    model = playerModel,
                                    onTogglePlay = viewModel::onToggleMiniPlayer,
                                    onDismiss = viewModel::onDismissMiniPlayer,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        val selectedLesson = uiState.selectedLesson
        AnimatedVisibility(
            visible = selectedLesson != null,
            enter = fadeIn() + slideInVertically { it / 6 },
            exit = fadeOut() + slideOutVertically { it / 6 }
        ) {
            if (selectedLesson != null) {
                LessonDetailSheet(
                    lesson = selectedLesson,
                    thoughts = uiState.selectedLessonThoughts,
                    thoughtDraft = uiState.detailThoughtDraft,
                    audioState = uiState.audioState,
                    onDismiss = viewModel::onCloseLessonDetail,
                    onListenLesson = { viewModel.onListenLesson(selectedLesson) },
                    onToggleSave = { viewModel.onToggleSave(selectedLesson.dayNumber) },
                    onToggleComplete = { viewModel.onToggleComplete(selectedLesson.dayNumber) },
                    onToggleRevisit = { viewModel.onToggleRevisit(selectedLesson.dayNumber) },
                    onToggleSavePrinciple = { viewModel.onToggleSavePrinciple(selectedLesson.dayNumber) },
                    onThoughtDraftChange = viewModel::onDetailThoughtDraftChange,
                    onSubmitThought = { viewModel.onSubmitThought(selectedLesson.dayNumber, isDetail = true) },
                    onDeleteThought = viewModel::onDeleteThought,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                )
            }
        }
    }
}

@Composable
private fun StoicNavHost(
    navController: NavHostController,
    viewModel: StoicViewModel,
    uiState: StoicUiState,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = StoicDestination.TODAY.route,
        modifier = modifier
    ) {
        composable(StoicDestination.TODAY.route) {
            TodayScreen(
                uiState = uiState,
                onListenLesson = { lesson -> viewModel.onListenLesson(lesson) },
                onToggleSave = viewModel::onToggleSave,
                onToggleComplete = viewModel::onToggleComplete,
                onToggleRevisit = viewModel::onToggleRevisit,
                onToggleSavePrinciple = viewModel::onToggleSavePrinciple,
                onThoughtDraftChange = viewModel::onThoughtDraftChange,
                onSubmitThought = { day -> viewModel.onSubmitThought(day, isDetail = false) },
                onDeleteThought = viewModel::onDeleteThought,
                contentPadding = PaddingValues(0.dp)
            )
        }
        composable(StoicDestination.LIBRARY.route) {
            LibraryScreen(
                uiState = uiState,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onSelectDiscipline = viewModel::onSelectDiscipline,
                onSelectConcept = viewModel::onSelectConcept,
                onClearFilters = viewModel::onClearLibraryFilters,
                onOpenLesson = viewModel::onOpenLesson,
                onToggleSave = viewModel::onToggleSave,
                contentPadding = PaddingValues(0.dp)
            )
        }
        composable(StoicDestination.WISDOM.route) {
            MyWisdomScreen(
                uiState = uiState,
                onSelectTab = viewModel::onSelectWisdomTab,
                onOpenLesson = viewModel::onOpenLesson,
                onToggleSaveLesson = viewModel::onToggleSave,
                onToggleSavePrinciple = viewModel::onToggleSavePrinciple,
                onDeleteThought = viewModel::onDeleteThought
            )
        }
        composable(StoicDestination.PROGRESS.route) {
            ProgressScreen(
                uiState = uiState,
                onSelectRange = viewModel::onSelectRange,
                onOpenLesson = viewModel::onOpenLesson
            )
        }
        composable(StoicDestination.SETTINGS.route) {
            SettingsScreen(
                uiState = uiState,
                onSetPreferredName = viewModel::onSetPreferredName,
                onSetNarrationEnabled = viewModel::onSetNarrationEnabled,
                onSetPlaybackSpeed = viewModel::onSetPlaybackSpeed,
                onSetVoiceProfile = viewModel::onSetVoiceProfile,
                onSetAmbientBedEnabled = viewModel::onSetAmbientBedEnabled,
                onSetMorningSchedule = viewModel::onSetMorningSchedule,
                onSetEveningSchedule = viewModel::onSetEveningSchedule,
                onSetThemeMode = viewModel::onSetThemeMode,
                onSetNotificationsEnabled = viewModel::onSetNotificationsEnabled,
                onSetPrivacyLocalOnly = viewModel::onSetPrivacyLocalOnly
            )
        }
    }
}

@Composable
private fun StoicBottomBar(
    currentRoute: String,
    onNavigate: (StoicDestination) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        StoicDestination.entries.forEach { destination ->
            val selected = currentRoute == destination.route
            val label = stringResource(destination.labelRes)
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(destination) },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag(destination.testTag)
            )
        }
    }
}

@Composable
private fun StoicNavigationRail(
    currentRoute: String,
    onNavigate: (StoicDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        StoicDestination.entries.forEach { destination ->
            val selected = currentRoute == destination.route
            val label = stringResource(destination.labelRes)
            NavigationRailItem(
                selected = selected,
                onClick = { onNavigate(destination) },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag(destination.testTag)
            )
        }
    }
}
