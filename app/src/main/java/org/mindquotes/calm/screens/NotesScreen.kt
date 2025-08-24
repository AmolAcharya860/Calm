package org.mindquotes.calm.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.mindquotes.calm.components.GridItem
import org.mindquotes.calm.components.ListItem
import org.mindquotes.calm.components.Toolbar
import org.mindquotes.calm.viewModel.NoteViewModel

@Composable
fun NotesScreen(
    onAddNote: () -> Unit,
    onEditNote: (Int) -> Unit,
    viewModel: NoteViewModel
) {
    val notes by viewModel.notes.collectAsState()
    var isGrid by remember { mutableStateOf(true) }

    Scaffold(
        Modifier.padding(18.dp),
        topBar = {Toolbar(
            onLayoutSwitch = {isGrid =!isGrid},
            layoutIcon = if (isGrid) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView // change icon

        )},
        floatingActionButton = {
            FloatingActionButton(onClick = onAddNote) {
                Icon(Icons.Default.Add, contentDescription = "Add Note")
            }
        }
    ) { scaffoldPadding ->
            if (isGrid) {
                LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(2),
                modifier = Modifier
                    .padding(
                        start = scaffoldPadding.calculateStartPadding(LayoutDirection.Ltr),
                        top = scaffoldPadding.calculateTopPadding(),
                        end = scaffoldPadding.calculateEndPadding(LayoutDirection.Ltr),
                        bottom = scaffoldPadding.calculateBottomPadding()
                    )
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
                            onClick = { onEditNote(note.id) }
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .padding(scaffoldPadding)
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
                            onClick = { onEditNote(note.id) }
                        )
                    }
                }


            }
    }
}
