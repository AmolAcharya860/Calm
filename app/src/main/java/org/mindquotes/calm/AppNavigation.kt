package org.mindquotes.calm

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.mindquotes.calm.screens.HomeScreen
import org.mindquotes.calm.screens.LoginScreen
import org.mindquotes.calm.screens.NoteEditorScreen
import org.mindquotes.calm.screens.NotesScreen
import org.mindquotes.calm.screens.ProfileScreen
import org.mindquotes.calm.screens.SplashScreen
import org.mindquotes.calm.viewModel.AuthViewModel
import org.mindquotes.calm.viewModel.NoteViewModel

@Composable
fun AppNavigation(authViewModel : AuthViewModel = viewModel()) {
    val navController = rememberNavController()
    val authState by authViewModel.authState.collectAsState()
    val noteViewModel: NoteViewModel = viewModel()

    LaunchedEffect(authState) {
        when(authState) {
            AuthState.LOADING -> navController.navigate("splash") {
                popUpTo(0)
            }
            AuthState.LOGGED_OUT -> navController.navigate("login") {
                popUpTo(0)
            }
            AuthState.LOGGED_IN -> navController.navigate("noteScreen") {
                popUpTo(0)
            }
        }
    }

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") { SplashScreen(authViewModel) }
        composable("login") { LoginScreen(onLoginSuccess = { authViewModel.setLogin() }) }
        composable("home") { HomeScreen(navController) }
        composable("profile") { ProfileScreen() }
        composable("noteScreen") { NotesScreen(
            viewModel = noteViewModel,
            onAddNote = { navController.navigate("editor/-1") },
            onEditNote = { noteId ->
                navController.navigate("editor/$noteId")
            },
            navController = navController
        ) }
        composable("editor") { NoteEditorScreen(noteViewModel, null, onSaved = { navController.popBackStack() }) }
        composable("editor/{noteId}") { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")?.toIntOrNull()
            NoteEditorScreen(
                noteId = noteId,
                viewModel = noteViewModel,
                onSaved = { navController.popBackStack() }
            )
        }
    }
}