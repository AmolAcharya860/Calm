package org.mindquotes.calm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.auth.api.signin.GoogleSignIn
import org.mindquotes.calm.data.DatabaseProvider
import org.mindquotes.calm.data.NoteRepository
import org.mindquotes.calm.viewModel.NoteViewModel
import org.mindquotes.calm.viewModel.NoteViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = DatabaseProvider.getDatabase(this)
        val account = GoogleSignIn.getLastSignedInAccount(this)
        val driveService = buildDriveService(account, this)
        val repository = NoteRepository(db.noteDao(), driveService)
        val viewModelFactory = NoteViewModelFactory(repository)
        val viewModel: NoteViewModel = ViewModelProvider(this, viewModelFactory)[NoteViewModel::class.java]
 //       viewModel.restoreNotes()
        setContent {
            AppNavigation()
        }
    }
}
