package com.smaran.feature.occasions

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val OCCASIONS_ROUTE = "occasions"
const val ADD_OCCASION_ROUTE = "occasions/add"

fun NavGraphBuilder.occasionsScreen(onOpenMenu: () -> Unit, onAddOccasion: () -> Unit) {
    composable(OCCASIONS_ROUTE) {
        OccasionsRoute(onOpenMenu = onOpenMenu, onAddOccasion = onAddOccasion)
    }
}

fun NavGraphBuilder.addOccasionScreen(onFinished: () -> Unit) {
    composable(ADD_OCCASION_ROUTE) {
        AddOccasionRoute(onFinished = onFinished)
    }
}
