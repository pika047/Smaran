package com.smaran.feature.upcoming

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val UPCOMING_ROUTE = "upcoming"

fun NavGraphBuilder.upcomingScreen(onOpenMenu: () -> Unit, onAddNote: () -> Unit) {
    composable(UPCOMING_ROUTE) {
        UpcomingRoute(onOpenMenu = onOpenMenu, onAddNote = onAddNote)
    }
}
