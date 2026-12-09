package com.smaran.feature.backup

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val BACKUP_ROUTE = "backup"

fun NavGraphBuilder.backupScreen(onOpenMenu: () -> Unit) {
    composable(BACKUP_ROUTE) {
        BackupRoute(onOpenMenu = onOpenMenu)
    }
}
