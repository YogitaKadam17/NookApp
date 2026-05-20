package com.nook.app.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nook.app.ui.todo.DoScreen
import com.nook.app.ui.home.HomeScreen
import com.nook.app.ui.notes.NoteEditorScreen
import com.nook.app.ui.notes.NotesScreen
import com.nook.app.ui.keeps.KeepEditorScreen
import com.nook.app.ui.keeps.KeepsScreen
import com.nook.app.ui.write.WriteEditorScreen
import com.nook.app.ui.write.WriteScreen

@Composable
fun NookNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in Screen.bottomNavRoutes

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NookBottomBar(navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateTo = { destination ->
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(Screen.Write.route) {
                WriteScreen(
                    onNavigateToEditor = { entryId, type ->
                        navController.navigate(
                            Screen.WriteEditor.createRoute(
                                entryId = entryId,
                                type = type?.name
                            )
                        )
                    }
                )
            }
            composable(
                route = Screen.WriteEditor.route,
                arguments = listOf(
                    navArgument(Screen.WriteEditor.ARG_ENTRY_ID) { type = NavType.LongType },
                    navArgument(Screen.WriteEditor.ARG_TYPE) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) {
                WriteEditorScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Keeps.route) {
                KeepsScreen(
                    onNavigateToEditor = { keepId ->
                        navController.navigate(Screen.KeepEditor.createRoute(keepId))
                    }
                )
            }
            composable(
                route = Screen.KeepEditor.route,
                arguments = listOf(
                    navArgument(Screen.KeepEditor.ARG_KEEP_ID) { type = NavType.LongType }
                )
            ) {
                KeepEditorScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Do.route) {
                DoScreen()
            }
            composable(Screen.Notes.route) {
                NotesScreen(
                    onNavigateToEditor = { noteId ->
                        navController.navigate(Screen.NoteEditor.createRoute(noteId))
                    }
                )
            }
            composable(
                route = Screen.NoteEditor.route,
                arguments = listOf(
                    navArgument(Screen.NoteEditor.ARG_NOTE_ID) { type = NavType.LongType }
                )
            ) {
                NoteEditorScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
