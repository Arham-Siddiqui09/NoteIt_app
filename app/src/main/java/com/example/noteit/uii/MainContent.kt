package com.example.noteit.uii

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.noteit.navigation.NavGraph
import com.example.noteit.viewmodel.NoteViewModel

@Composable
fun MainContent() {
    val navController = rememberNavController()
    val noteViewModel: NoteViewModel = viewModel()

    NavGraph(
        navController = navController,
        noteViewModel = noteViewModel
    )
}


