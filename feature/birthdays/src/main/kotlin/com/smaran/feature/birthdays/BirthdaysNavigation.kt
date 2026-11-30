package com.smaran.feature.birthdays

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val BIRTHDAYS_ROUTE = "birthdays"
const val ADD_BIRTHDAY_ROUTE = "birthdays/add"

fun NavGraphBuilder.birthdaysScreen(onOpenMenu: () -> Unit, onAddBirthday: () -> Unit) {
    composable(BIRTHDAYS_ROUTE) {
        BirthdaysRoute(onOpenMenu = onOpenMenu, onAddBirthday = onAddBirthday)
    }
}

fun NavGraphBuilder.addBirthdayScreen(onFinished: () -> Unit) {
    composable(ADD_BIRTHDAY_ROUTE) {
        AddBirthdayRoute(onFinished = onFinished)
    }
}
