package com.sipun.netspeedindicator.ui.util

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDeepLink
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import kotlin.reflect.KType

private const val ENTER_DURATION = 240
private const val EXIT_DURATION = 200

fun getDefaultEnterTransition(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition =
    {
        fadeIn(tween(ENTER_DURATION, easing = FastOutSlowInEasing)) +
            slideInHorizontally(tween(ENTER_DURATION, easing = FastOutSlowInEasing)) { it / 12 } +
            scaleIn(tween(ENTER_DURATION, easing = FastOutSlowInEasing), initialScale = 0.97f)
    }

fun getDefaultExitTransition(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition =
    {
        fadeOut(tween(180, easing = FastOutLinearInEasing)) +
            slideOutHorizontally(tween(EXIT_DURATION, easing = FastOutSlowInEasing)) { -it / 16 }
    }

fun getDefaultPopEnterTransition(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition =
    {
        fadeIn(tween(220, easing = FastOutSlowInEasing)) +
            scaleIn(tween(220, easing = FastOutSlowInEasing), initialScale = 0.96f)
    }

fun getDefaultPopExitTransition(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition =
    {
        fadeOut(tween(190, easing = FastOutLinearInEasing)) +
            slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 8 } +
            scaleOut(tween(220, easing = FastOutSlowInEasing), targetScale = 0.94f)
    }

fun getTabEnterTransition(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition =
    {
        fadeIn(tween(200, easing = FastOutSlowInEasing)) +
            scaleIn(tween(200, easing = FastOutSlowInEasing), initialScale = 0.985f)
    }

fun getTabExitTransition(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition =
    {
        fadeOut(tween(150, easing = FastOutLinearInEasing))
    }

inline fun <reified T : Any> NavGraphBuilder.appNavComposable(
    typeMap: Map<KType, NavType<*>> = emptyMap(),
    deepLinks: List<NavDeepLink> = emptyList(),
    noinline enterTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition?)? = getDefaultEnterTransition(),
    noinline exitTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition?)? = getDefaultExitTransition(),
    noinline popEnterTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition?)? = getDefaultPopEnterTransition(),
    noinline popExitTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition?)? = getDefaultPopExitTransition(),
    noinline content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit
) {
    composable<T>(
        typeMap = typeMap,
        deepLinks = deepLinks,
        enterTransition = enterTransition,
        exitTransition = exitTransition,
        popEnterTransition = popEnterTransition,
        popExitTransition = popExitTransition,
        content = content
    )
}
