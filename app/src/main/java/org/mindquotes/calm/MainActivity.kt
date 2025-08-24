package org.mindquotes.calm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import org.mindquotes.calm.data.AppDatabase
import org.mindquotes.calm.data.DatabaseProvider
import org.mindquotes.calm.data.NoteRepository
import org.mindquotes.calm.screens.NotesScreen
import org.mindquotes.calm.screens.ProfileScreen
import org.mindquotes.calm.ui.theme.CalmTheme
import org.mindquotes.calm.viewModel.NoteViewModel
import org.mindquotes.calm.viewModel.NoteViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = DatabaseProvider.getDatabase(this)
        val repository = NoteRepository(db.noteDao())
        val viewModelFactory = NoteViewModelFactory(repository)
        val viewModel: NoteViewModel = ViewModelProvider(this, viewModelFactory)[NoteViewModel::class.java]

        setContent {
            AppNavigation()
        }
    }
}
