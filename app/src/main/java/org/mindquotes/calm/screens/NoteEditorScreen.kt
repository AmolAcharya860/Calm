package org.mindquotes.calm.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraEnhance
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CopyAll
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.mindquotes.calm.components.BottomBar
import org.mindquotes.calm.components.BottomSheet
import org.mindquotes.calm.components.BottomSheetType
import org.mindquotes.calm.entity.Note
import org.mindquotes.calm.viewModel.NoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    viewModel: NoteViewModel,
    noteId: Int? = null,
    onSaved: () -> Unit = {},
    noteColorArgb: Int?,
) {
    val notes by viewModel.notes.collectAsState()
    val existingNote = notes.find { it.id == noteId }

    var title by remember { mutableStateOf(existingNote?.title ?: "") }
    var content by remember { mutableStateOf(existingNote?.content ?: "") }

    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var currentSheet by remember { mutableStateOf<BottomSheetType?>(null) }

    var selectedColor by remember { mutableStateOf(Color.White) }

    LaunchedEffect(noteId) {
        val existingNote = viewModel.notes.value.find { it.id == noteId }
        selectedColor = noteColorArgb?.let { Color(it) } ?: existingNote?.let { Color(it.color) } ?: Color.White
    }


    BackHandler {
        if (currentSheet != null) {
            currentSheet = null
        } else {
            val note = Note(
                id = existingNote?.id ?: 0,
                title = title,
                content = content,
                timestamp = System.currentTimeMillis(),
                color = selectedColor.toArgb()
            )
            if (noteId == -1 || existingNote == null) {
                viewModel.addNote(note)
            } else {
                viewModel.updateNote(note)
            }
            onSaved()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (noteId == -1) "New Note" else "Edit Note") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (noteId == -1) {
                            val note = Note(
                                title = title,
                                content = content,
                                timestamp = System.currentTimeMillis(),
                                color = selectedColor.toArgb()
                            )
                            viewModel.addNote(note)
                        } else {
                            existingNote?.let {
                                viewModel.updateNote(
                                    it.copy(
                                        title = title,
                                        content = content,
                                        timestamp = System.currentTimeMillis(),
                                        color = selectedColor.toArgb()
                                    )
                                )
                            }
                        }
                        onSaved()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    navigationIconContentColor = Color.Black,
                    titleContentColor = Color.Black
                ),
                actions = {
                    // Save Button
                    IconButton(onClick = {
                        if (noteId == -1) {
                            val note = Note(
                                title = title,
                                content = content,
                                timestamp = System.currentTimeMillis(),
                                color = selectedColor.toArgb()
                            )
                            viewModel.addNote(note)
                        } else {
                            existingNote?.let {
                                viewModel.updateNote(
                                    it.copy(
                                        title = title,
                                        content = content,
                                        timestamp = System.currentTimeMillis(),
                                        color = selectedColor.toArgb()
                                    )
                                )
                            }
                        }
                        onSaved()
                    }) {
                        Icon(Icons.Default.PinDrop, contentDescription = "Save")
                    }

                    // Notification Button
                    IconButton(onClick = {
                        currentSheet = BottomSheetType.COLOR
                    }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                    }

                    // Archive Button
                    IconButton(onClick = {
                        currentSheet = BottomSheetType.MORE
                    }) {
                        Icon(Icons.Default.Archive, contentDescription = "Archive")
                    }
                }
            )
        },
        bottomBar = {
            BottomBar(
                onAddClick = { coroutineScope.launch { currentSheet = BottomSheetType.ADD } },
                onColorClick = { coroutineScope.launch { currentSheet = BottomSheetType.COLOR } },
                onFontClick = { coroutineScope.launch { currentSheet = BottomSheetType.FONT } },
                onMoreClick = { coroutineScope.launch { currentSheet = BottomSheetType.MORE } }
            )
        },
        containerColor = selectedColor
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = {
                    Text(
                        "Title",
                        fontSize = 24.sp,
                        color = Color.Gray
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(fontSize = 24.sp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    errorContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                placeholder = { Text("Note") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                maxLines = Int.MAX_VALUE,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    errorContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                )
            )
        }
    }

    // 🔹 Show BottomSheet if currentSheet is set
    currentSheet?.let { type ->
        BottomSheet(
            sheetState = sheetState,
            onDismiss = { currentSheet = null }
        ) {
            when (type) {
                BottomSheetType.COLOR -> ColorPaletteSheetContent(
                    onColorSelected = { color ->
                        selectedColor = color
                        coroutineScope.launch { sheetState.hide() }
                            .invokeOnCompletion { currentSheet = null }
                    }
                )

                BottomSheetType.ADD -> AddSheetContent()
                BottomSheetType.FONT -> NotificationSheetContent()
                BottomSheetType.MORE -> MoreOptionsSheetContent()
            }
        }
    }
}

@Composable
fun ColorPaletteSheetContent(onColorSelected: (Color) -> Unit) {
    val colors = listOf(
        Color(0xFFFFFFFF), Color(0xFFFFF8E1), Color(0xFFFFF59D),
        Color(0xFFFFE0B2), Color(0xFFFFCDD2), Color(0xFFF8BBD0),
        Color(0xFFE1BEE7), Color(0xFFD1C4E9), Color(0xFFC5CAE9),
        Color(0xFFBBDEFB), Color(0xFFB2EBF2), Color(0xFFB2DFDB),
        Color(0xFFC8E6C9), Color(0xFFDCEDC8), Color(0xFFF0F4C3),
        Color(0xFFFFF9C4)
    )

    Column(modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)) {
        Text("Colour", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            colors.forEach { color ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = 1.dp,
                            color = Color.Black.copy(alpha = 0.4f),
                            shape = CircleShape
                        )
                        .clickable { onColorSelected(color) })
            }
        }
    }
}


@Composable
fun AddSheetContent() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {  }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = Icons.Default.CameraEnhance,
                contentDescription = "Take Photo",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Take Photo",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {  }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = Icons.Default.Image,
                contentDescription = "Add Image",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Add Image",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {  }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = Icons.Default.Draw,
                contentDescription = "Drawing",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Drawing",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {  }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Recording",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Recording",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {  }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = Icons.Default.CheckBox,
                contentDescription = "Tick Boxes",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Tick Boxes",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
fun NotificationSheetContent() {
    Text("Notifications", style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(8.dp))
    Text("Enable push")
    Text("Enable email")
}

@Composable
fun MoreOptionsSheetContent() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {  }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Delete",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {  }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = Icons.Default.CopyAll,
                contentDescription = "Make a Copy",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Make a copy",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {  }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Send",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Send",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {  }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = Icons.Default.ManageAccounts,
                contentDescription = "Collaborator",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Collaborator",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {  }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = Icons.Default.Label,
                contentDescription = "Labels",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Labels",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {  }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = Icons.Default.HelpOutline,
                contentDescription = "Help & Feedback",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Help & Feedback",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
