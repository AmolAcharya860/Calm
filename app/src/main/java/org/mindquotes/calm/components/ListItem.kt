package org.mindquotes.calm.components

import android.graphics.pdf.models.ListItem
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
@Preview
fun ListItemPreview() {
    ListItem(
        title = "Sample Title",
        description = "This is a sample description.",
        modifier = Modifier,
        onClick = {}
    )
}

@Composable
fun ListItem(
    title: String,
    description: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card (
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .clickable { onClick() }
            .padding(horizontal = 8.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            Column {
                Text(
                    text = title,
                    modifier = Modifier
                        .padding(8.dp)
                )

                Text(
                    text = description,
                    modifier = Modifier
                        .padding(8.dp)
                )
            }
        }
    }
}