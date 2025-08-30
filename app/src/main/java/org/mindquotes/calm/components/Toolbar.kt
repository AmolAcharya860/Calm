package org.mindquotes.calm.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import coil.compose.rememberAsyncImagePainter
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Toolbar(
    modifier: Modifier = Modifier,
    onNavClick: () -> Unit = {},
    onLayoutSwitch: () -> Unit = {},
    layoutIcon: ImageVector = Icons.Default.ViewModule,
    sortIcon: ImageVector = Icons.Default.ViewModule,
    profileImageUrl: String?,
    onProfileClick: () -> Unit = {}
) {
    TopAppBar(
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        title = {
            Box(modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)) {
                TextField(
                    value = "",
                    onValueChange = {},
                    placeholder = { Text("Search Note") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 38.dp)
                        .clip(RoundedCornerShape(28.dp)),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    singleLine = true,
                    trailingIcon = {
                        Row {
                            IconButton(
                                onClick = onLayoutSwitch,
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Icon(layoutIcon, contentDescription = "Switch layout")
                            }
                            IconButton(
                                onClick = {  },
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Icon(sortIcon, contentDescription = "Switch layout")
                            }
                        }
                    }
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onNavClick) {
                Icon(Icons.Default.Menu, contentDescription = "Menu")
            }
        },
        actions = {
            IconButton(onClick = onProfileClick) {
                if (profileImageUrl != null) {
                    // Load profile image from URL if available
                    Image(
                        painter = rememberAsyncImagePainter(profileImageUrl),
                        contentDescription = "Profile",
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                    )
                    return@IconButton
                }
            }
        }
    )
}
