package com.dharmatone.app.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dharmatone.app.core.common.appViewModelFactory
import com.dharmatone.app.core.di.AppContainer
import com.dharmatone.app.ui.components.AppBottomBar
import com.dharmatone.app.ui.components.MiniPlayerBar
import com.dharmatone.app.ui.screens.library.LibraryScreen
import com.dharmatone.app.ui.screens.library.LibraryViewModel
import com.dharmatone.app.ui.screens.sanctuary.SanctuaryScreen
import com.dharmatone.app.ui.screens.sanctuary.SanctuaryViewModel
import com.dharmatone.app.ui.screens.stage.StageScreen
import com.dharmatone.app.ui.screens.stage.StageViewModel
import com.dharmatone.app.ui.screens.studio.StudioScreen
import com.dharmatone.app.ui.screens.studio.StudioViewModel
import com.dharmatone.app.ui.theme.LocalAppColors

/**
 * Root navigation container wiring the 4 Buddhist music destinations and persistent mini-player.
 */
@Composable
fun AppNavHost(
    appContainer: AppContainer,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val playbackState by appContainer.playbackController.playbackState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = LocalAppColors.current.canvasBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Column {
                if (currentRoute != AppRoute.Stage.route) {
                    MiniPlayerBar(
                        playbackState = playbackState,
                        onOpenStage = { navigateToTopLevel(navController, AppRoute.Stage.route) },
                        onTogglePlayPause = { appContainer.playbackController.togglePlayPause() },
                        onSkipNext = { appContainer.playbackController.skipNext() }
                    )
                }
                AppBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { destination ->
                        navigateToTopLevel(navController, destination.route.route)
                    }
                )
            }
        }
    ) { innerPadding ->
        AppNavGraph(
            appContainer = appContainer,
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun AppNavGraph(
    appContainer: AppContainer,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.Stage.route,
        modifier = modifier
    ) {
        composable(AppRoute.Stage.route) {
            val viewModel: StageViewModel = viewModel(
                factory = appViewModelFactory {
                    StageViewModel(
                        playbackController = appContainer.playbackController,
                        preferencesRepository = appContainer.preferencesRepository,
                        userProgressRepository = appContainer.userProgressRepository,
                        hapticEngine = appContainer.hapticEngine
                    )
                }
            )
            StageScreen(viewModel = viewModel)
        }
        composable(AppRoute.Library.route) {
            val viewModel: LibraryViewModel = viewModel(
                factory = appViewModelFactory {
                    LibraryViewModel(
                        playbackController = appContainer.playbackController,
                        userProgressRepository = appContainer.userProgressRepository,
                        preferencesRepository = appContainer.preferencesRepository,
                        hapticEngine = appContainer.hapticEngine,
                        timeProvider = appContainer.timeProvider
                    )
                }
            )
            LibraryScreen(
                viewModel = viewModel,
                onNavigateToStage = { navigateToTopLevel(navController, AppRoute.Stage.route) }
            )
        }
        composable(AppRoute.Studio.route) {
            val viewModel: StudioViewModel = viewModel(
                factory = appViewModelFactory {
                    StudioViewModel(
                        playbackController = appContainer.playbackController,
                        userProgressRepository = appContainer.userProgressRepository,
                        preferencesRepository = appContainer.preferencesRepository,
                        hapticEngine = appContainer.hapticEngine,
                        timeProvider = appContainer.timeProvider
                    )
                }
            )
            StudioScreen(viewModel = viewModel)
        }
        composable(AppRoute.Sanctuary.route) {
            val viewModel: SanctuaryViewModel = viewModel(
                factory = appViewModelFactory {
                    SanctuaryViewModel(
                        preferencesRepository = appContainer.preferencesRepository,
                        userProgressRepository = appContainer.userProgressRepository,
                        hapticEngine = appContainer.hapticEngine,
                        timeProvider = appContainer.timeProvider
                    )
                }
            )
            SanctuaryScreen(viewModel = viewModel)
        }
    }
}

private fun navigateToTopLevel(
    navController: NavHostController,
    targetRoute: String
) {
    navController.navigate(targetRoute) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
