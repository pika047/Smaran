package com.smaran.app.navigation

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.smaran.app.R
import com.smaran.core.ui.theme.Dimens
import com.smaran.feature.backup.BACKUP_ROUTE
import com.smaran.feature.backup.backupScreen
import com.smaran.feature.occasions.ADD_OCCASION_ROUTE
import com.smaran.feature.occasions.OCCASIONS_ROUTE
import com.smaran.feature.occasions.addOccasionScreen
import com.smaran.feature.occasions.occasionsScreen
import com.smaran.feature.notebook.NOTEBOOK_EDIT_ROUTE
import com.smaran.feature.notebook.NOTEBOOK_ROUTE
import com.smaran.feature.notebook.notebookEditRoute
import com.smaran.feature.notebook.notebookEditScreen
import com.smaran.feature.notebook.notebookScreen
import com.smaran.feature.notes.ADD_NOTE_ROUTE
import com.smaran.feature.notes.addNoteScreen
import com.smaran.feature.settings.LANGUAGE_ROUTE
import com.smaran.feature.settings.languageScreen
import com.smaran.feature.today.TODAY_ROUTE
import com.smaran.feature.today.todayScreen
import com.smaran.feature.upcoming.UPCOMING_ROUTE
import com.smaran.feature.upcoming.upcomingScreen
import kotlinx.coroutines.launch

/** Places reachable from the side menu. Add an entry here to add a page to the menu. */
private enum class MenuDestination(val route: String, val label: Int, val icon: ImageVector) {
    Today(TODAY_ROUTE, R.string.menu_today, Icons.Filled.Home),
    Upcoming(UPCOMING_ROUTE, R.string.menu_upcoming, Icons.Filled.DateRange),
    Notebook(NOTEBOOK_ROUTE, R.string.menu_notebook, Icons.Filled.Create),
    Occasions(OCCASIONS_ROUTE, R.string.menu_occasions, Icons.Filled.Star),
    Backup(BACKUP_ROUTE, R.string.menu_backup, Icons.Filled.Refresh),
    Language(LANGUAGE_ROUTE, R.string.menu_language, Icons.Filled.Settings),
}

/**
 * Wires feature screens together inside a side menu.
 * Features never depend on each other, only on routes and callbacks passed in here.
 */
@Composable
fun SmaranNavHost() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val openMenu: () -> Unit = { scope.launch { drawerState.open() } }
    val addNote: () -> Unit = { navController.navigate(ADD_NOTE_ROUTE) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        // The menu only belongs to the list pages, not to the forms for adding or writing.
        gesturesEnabled = currentRoute !in FORM_ROUTES,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(Dimens.ItemSpacing))
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = Dimens.ItemSpacing),
                )
                MenuDestination.entries.forEach { destination ->
                    NavigationDrawerItem(
                        label = { Text(stringResource(destination.label), style = MaterialTheme.typography.titleLarge) },
                        icon = { Icon(destination.icon, contentDescription = null, modifier = Modifier.size(Dimens.IconSize)) },
                        selected = currentRoute == destination.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.goTo(destination.route)
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }
        },
    ) {
        NavHost(navController = navController, startDestination = TODAY_ROUTE) {
            todayScreen(onOpenMenu = openMenu, onAddNote = addNote)
            upcomingScreen(onOpenMenu = openMenu, onAddNote = addNote)
            occasionsScreen(onOpenMenu = openMenu, onAddOccasion = { navController.navigate(ADD_OCCASION_ROUTE) })
            addNoteScreen(onFinished = { navController.popBackStack() })
            addOccasionScreen(onFinished = { navController.popBackStack() })
            notebookScreen(onOpenMenu = openMenu, onOpenNote = { id -> navController.navigate(notebookEditRoute(id)) })
            notebookEditScreen(onFinished = { navController.popBackStack() })
            backupScreen(onOpenMenu = openMenu)
            languageScreen(onOpenMenu = openMenu)
        }
    }
}

private val FORM_ROUTES = setOf(ADD_NOTE_ROUTE, ADD_OCCASION_ROUTE, NOTEBOOK_EDIT_ROUTE)

/** Switches between menu pages without piling them up, so Back from any page returns to Today. */
private fun NavHostController.goTo(route: String) {
    if (currentDestination?.route == route) return
    navigate(route) {
        popUpTo(TODAY_ROUTE) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
