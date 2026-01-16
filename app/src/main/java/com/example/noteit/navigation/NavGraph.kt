package com.example.noteit.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.noteit.Screens.SettingsScreen
import com.example.noteit.ui.screens.AddEditNoteScreen
import com.example.noteit.ui.screens.HomeScreen
import com.example.noteit.ui.screens.SplashScreen
import com.example.noteit.viewmodel.NoteViewModel




@Composable
fun NavGraph(
    navController: NavHostController,
    noteViewModel: NoteViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {

        // 🔹 Splash
        composable(Screen.Splash.route) {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // 🔹 Home
        composable(Screen.Home.route) {
            HomeScreen(
                notes = noteViewModel.filteredNotes,   // ✅ IMPORTANT
                searchQuery = noteViewModel.searchQuery.value,
                onSearchQueryChange = {
                    noteViewModel.updateSearchQuery(it)
                },
                onAddNoteClick = {
                    navController.navigate(Screen.AddEdit.createRoute(null))
                },
                onNoteClick = { note ->
                    navController.navigate(Screen.AddEdit.createRoute(note.id))
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                }
            )

        }

        // 🔹 Settings (✅ CORRECT PLACE)
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // 🔹 Add / Edit
        composable(
            route = Screen.AddEdit.route,
            arguments = listOf(
                navArgument("noteId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->

            val noteId = backStackEntry.arguments?.getString("noteId")
            val note = noteViewModel.getNoteById(noteId)

            AddEditNoteScreen(
                noteId = note?.id,
                initialTitle = note?.title ?: "",
                initialContent = note?.content ?: "",
                onBackClick = {
                    navController.popBackStack()
                },
                onSaveNote = { title, content ->
                    noteViewModel.saveNote(noteId, title, content)
                    navController.popBackStack()
                },
                onDeleteNote = {
                    noteViewModel.deleteNote(noteId)
                    navController.popBackStack()
                }
            )
        }
    }
}
