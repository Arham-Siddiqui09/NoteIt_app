package com.example.noteit.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object AddEdit : Screen("add_edit?noteId={noteId}") {
        fun createRoute(noteId: String?) =
            if (noteId == null) "add_edit"
            else "add_edit?noteId=$noteId"
    }
    object Settings : Screen("settings")
}

