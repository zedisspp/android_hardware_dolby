/*
 * Copyright (C) 2024-2025 Lunaris AOSP
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.dolby.ui.screens

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.lunaris.dolby.ui.viewmodel.AppProfileViewModel
import org.lunaris.dolby.ui.viewmodel.DolbyViewModel
import org.lunaris.dolby.ui.viewmodel.EqualizerViewModel

sealed class Screen(val route: String) {
    object Settings : Screen("settings")
    object Equalizer : Screen("equalizer")
    object Advanced : Screen("advanced")
    object AppProfiles : Screen("app_profiles")
    object ImportExport : Screen("import_export")
}

@Composable
fun DolbyNavHost(
    dolbyViewModel: DolbyViewModel,
    equalizerViewModel: EqualizerViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Settings.route,
        enterTransition = { pageEnter(pop = false) },
        exitTransition = { pageExit(pop = false) },
        popEnterTransition = { pageEnter(pop = true) },
        popExitTransition = { pageExit(pop = true) }
    ) {
        composable(Screen.Settings.route) {
            ModernDolbySettingsScreen(
                viewModel = dolbyViewModel,
                navController = navController
            )
        }

        composable(Screen.Equalizer.route) {
            LaunchedEffect(Unit) {
                equalizerViewModel.loadEqualizer()
            }
            
            ModernEqualizerScreen(
                viewModel = equalizerViewModel,
                navController = navController
            )
        }

        composable(Screen.Advanced.route) {
            ModernAdvancedSettingsScreen(
                viewModel = dolbyViewModel,
                navController = navController
            )
        }
        
        composable(Screen.AppProfiles.route) {
            val context = LocalContext.current
            val appProfileViewModel: AppProfileViewModel = viewModel(
                factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(
                    context.applicationContext as android.app.Application
                )
            )
            
            AppProfileScreen(
                viewModel = appProfileViewModel,
                navController = navController
            )
        }
        
        composable(Screen.ImportExport.route) {
            PresetImportExportScreen(
                viewModel = equalizerViewModel,
                navController = navController
            )
        }
    }
}

private fun routeOrder(route: String?): Int = when (route) {
    Screen.Settings.route -> 0
    Screen.Equalizer.route -> 1
    Screen.Advanced.route -> 2
    Screen.AppProfiles.route -> 3
    Screen.ImportExport.route -> 3
    else -> 0
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.pageDirection(pop: Boolean): Int {
    val from = routeOrder(initialState.destination.route)
    val to = routeOrder(targetState.destination.route)
    val forward = if (pop) to < from else to >= from
    return if (forward) 1 else -1
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.pageEnter(pop: Boolean): EnterTransition {
    val direction = pageDirection(pop)
    return slideInHorizontally(
        initialOffsetX = { width -> direction * width / 7 },
        animationSpec = spring(
            dampingRatio = 0.9f,
            stiffness = Spring.StiffnessMediumLow
        )
    ) + fadeIn(animationSpec = tween(durationMillis = 220)) +
        scaleIn(
            initialScale = 0.985f,
            animationSpec = tween(durationMillis = 260)
        )
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.pageExit(pop: Boolean): ExitTransition {
    val direction = pageDirection(pop)
    return slideOutHorizontally(
        targetOffsetX = { width -> -direction * width / 10 },
        animationSpec = spring(
            dampingRatio = 0.95f,
            stiffness = Spring.StiffnessMediumLow
        )
    ) + fadeOut(animationSpec = tween(durationMillis = 180)) +
        scaleOut(
            targetScale = 0.99f,
            animationSpec = tween(durationMillis = 220)
        )
}
