package com.sipun.netspeedindicator.ui.screens.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sipun.netspeedindicator.ui.components.AppBottomNavigation
import com.sipun.netspeedindicator.ui.components.GlassOverlayHost
import com.sipun.netspeedindicator.ui.components.LocalGlassBackdrop
import com.sipun.netspeedindicator.ui.components.LocalGlassOverlayHost
import com.sipun.netspeedindicator.ui.components.LocalInsideGlassBackdrop
import com.sipun.netspeedindicator.ui.navigation.MainRoute
import com.sipun.netspeedindicator.ui.screens.main.appusage.AppDataUsageScreen
import com.sipun.netspeedindicator.ui.screens.main.history.HistoryScreen
import com.sipun.netspeedindicator.ui.screens.main.home.HomeScreen
import com.sipun.netspeedindicator.ui.screens.main.settings.SettingsScreen
import com.sipun.netspeedindicator.ui.util.LocalBottomBarVisible
import com.sipun.netspeedindicator.ui.util.LocalNavController
import com.sipun.netspeedindicator.ui.util.appNavComposable
import com.sipun.netspeedindicator.ui.util.getTabEnterTransition
import com.sipun.netspeedindicator.ui.util.getTabExitTransition
import io.github.itshedimisawi.vitro.glassBackdrop
import io.github.itshedimisawi.vitro.rememberGlassBackdrop

@Composable
fun MainScreen() {
    MainScreenContent(rememberNavController())
}

@Composable
fun MainScreenContent(navController: NavHostController) {
    val backdrop = rememberGlassBackdrop()
    val overlayHost = remember { GlassOverlayHost() }
    val bottomBarVisible = remember { mutableStateOf(true) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val destination = navBackStackEntry?.destination
    val destinationId = destination?.id
    val isOnHome = destination == null || destination.hasRoute<MainRoute.Home>()

    LaunchedEffect(destinationId) {
        bottomBarVisible.value = true
    }

    CompositionLocalProvider(
        LocalBottomBarVisible provides bottomBarVisible,
        LocalNavController provides navController,
        LocalGlassBackdrop provides backdrop,
        LocalGlassOverlayHost provides overlayHost
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .glassBackdrop(backdrop)
                    .statusBarsPadding()
            ) {
                CompositionLocalProvider(LocalInsideGlassBackdrop provides true) {
                    MainNavHost(
                        modifier = Modifier.fillMaxSize(),
                        navController = navController
                    )
                }
            }
            BackHandler(enabled = !isOnHome && overlayHost.content == null) {
                navController.popBackStack()
            }
            AnimatedVisibility(
                visible = bottomBarVisible.value && overlayHost.content == null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                AppBottomNavigation(
                    navController = navController,
                    backdrop = backdrop
                )
            }
            overlayHost.content?.invoke()
        }
    }
}

@Composable
private fun MainNavHost(modifier: Modifier, navController: NavHostController) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = MainRoute.Home
    ) {
        val tabEnter = getTabEnterTransition()
        val tabExit = getTabExitTransition()
        appNavComposable<MainRoute.Home>(
            enterTransition = tabEnter,
            exitTransition = tabExit,
            popEnterTransition = tabEnter,
            popExitTransition = tabExit
        ) { HomeScreen() }
        appNavComposable<MainRoute.History>(
            enterTransition = tabEnter,
            exitTransition = tabExit,
            popEnterTransition = tabEnter,
            popExitTransition = tabExit
        ) { HistoryScreen() }
        appNavComposable<MainRoute.AppDataUsage>(
            enterTransition = tabEnter,
            exitTransition = tabExit,
            popEnterTransition = tabEnter,
            popExitTransition = tabExit
        ) { AppDataUsageScreen() }
        appNavComposable<MainRoute.Settings>(
            enterTransition = tabEnter,
            exitTransition = tabExit,
            popEnterTransition = tabEnter,
            popExitTransition = tabExit
        ) { SettingsScreen() }
    }
}
