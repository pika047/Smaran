package com.smaran.feature.settings

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val LANGUAGE_ROUTE = "language"

fun NavGraphBuilder.languageScreen(onOpenMenu: () -> Unit) {
    composable(LANGUAGE_ROUTE) {
        LanguageRoute(onOpenMenu = onOpenMenu)
    }
}
