package org.mindquotes.calm

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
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
    val noteViewModel: NoteViewModel = viewModel()


    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(
                onTimeout = { isLoggedIn ->
                    if (isLoggedIn) {
                        navController.navigate("noteScreen") {
                            popUpTo("splash") { inclusive = true }
                        }
                    } else {
                        navController.navigate("login") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                }
            )
        }
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    authViewModel.setLogin()
                    navController.navigate("noteScreen") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("home") { HomeScreen(navController) }
        composable("profile") { ProfileScreen(navController, onBackClick = { navController.popBackStack() }) }
        composable("noteScreen") {
            NotesScreen(
                viewModel = noteViewModel,
                onAddNote = { navController.navigate("editor/-1/${Color.White.toArgb()}") },
                onEditNote = { noteId, noteColor ->
                    navController.navigate("editor/$noteId/${noteColor.toArgb()}")
                },
                navController = navController
            )
        }
        composable("editor") { NoteEditorScreen(noteViewModel, null, onSaved = { navController.popBackStack() }, noteColorArgb = Color.White.toArgb(), ) }

        // Editor Screen with optional arguments
        composable(
            route = "editor/{noteId}/{noteColor}",
            arguments = listOf(
                navArgument("noteId") { type = NavType.IntType; defaultValue = -1 },
                navArgument("noteColor") { type = NavType.IntType; defaultValue = Color.White.toArgb() }
            )
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getInt("noteId") ?: -1
            val noteColorArgb = backStackEntry.arguments?.getInt("noteColor") ?: Color.White.toArgb()

            NoteEditorScreen(
                noteId = noteId,
                viewModel = noteViewModel,
                onSaved = { navController.popBackStack() },
                noteColorArgb = noteColorArgb
            )
        }
    }
}