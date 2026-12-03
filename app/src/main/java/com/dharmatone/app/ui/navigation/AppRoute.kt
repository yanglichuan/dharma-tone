package com.dharmatone.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Strongly typed navigation routes for DharmaTone screens.
 */
sealed class AppRoute(val route: String) {
    data object Stage : AppRoute("stage")
    data object Library : AppRoute("library")
    data object Studio : AppRoute("studio")
    data object Sanctuary : AppRoute("sanctuary")
}

/**
 * Top-level destinations rendered in [com.dharmatone.app.ui.components.AppBottomBar].
 */
enum class TopLevelDestination(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    STAGE(
        route = AppRoute.Stage,
        label = "听禅",
        selectedIcon = Icons.Filled.GraphicEq,
        unselectedIcon = Icons.Outlined.GraphicEq
    ),
    LIBRARY(
        route = AppRoute.Library,
        label = "梵音",
        selectedIcon = Icons.Filled.LibraryMusic,
        unselectedIcon = Icons.Outlined.LibraryMusic
    ),
    STUDIO(
        route = AppRoute.Studio,
        label = "雅乐",
        selectedIcon = Icons.Filled.MusicNote,
        unselectedIcon = Icons.Outlined.MusicNote
    ),
    SANCTUARY(
        route = AppRoute.Sanctuary,
        label = "禅堂",
        selectedIcon = Icons.Filled.SelfImprovement,
        unselectedIcon = Icons.Outlined.SelfImprovement
    )
}
