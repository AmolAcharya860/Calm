package org.mindquotes.calm.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import org.mindquotes.calm.components.GridItem
import org.mindquotes.calm.components.ListItem
import org.mindquotes.calm.components.Toolbar
import org.mindquotes.calm.viewModel.NoteViewModel

@Composable
fun NotesScreen(
    onAddNote: () -> Unit,
    onEditNote: (Int, Color) -> Unit,
    viewModel: NoteViewModel,
    navController: NavController
) {
    val notes by viewModel.notes.collectAsState()
    var isGrid by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
    val profileUrl = prefs.getString("profile_url", null)

    Scaffold(
        Modifier.padding(8.dp),
        topBar = {Toolbar(
            onLayoutSwitch = {isGrid =!isGrid},
            layoutIcon = if (isGrid) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
            sortIcon = Icons.Default.Sort,
            profileImageUrl = profileUrl,
            onProfileClick = {
                navController.navigate("profile")
            }
        )},
        floatingActionButton = {
            FloatingActionButton(onClick = onAddNote) {
                Icon(Icons.Default.Add, contentDescription = "Add Note")
            }
        }
    ) { innerPadding ->
            if (isGrid) {
                LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(2),
                modifier = Modifier
                    .padding(innerPadding)
                    .systemBarsPadding()
                    .fillMaxSize(),
                contentPadding = PaddingValues(8.dp),
                verticalItemSpacing = 8.dp,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(count= notes.size) { note ->
                        val note = notes[note]
                        GridItem(
                            title = note.title,
                            description = note.content,
                            timestamp = note.timestamp,
                            color = note.color,
                            onClick = { onEditNote(note.id, Color(note.color)) }
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .padding(innerPadding)
                        .systemBarsPadding()
                        .fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                ) {
                    items(notes.size) { index ->
                        val note = notes[index]
                        ListItem(
                            title = note.title,
                            description = note.content,
                            timestamp = note.timestamp,
                            color = note.color,
                            onClick = { onEditNote(note.id, Color(note.color)) }
                        )
                    }
                }
            }
    }
}
