
package com.example.android1.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.android1.model.Painting
import kotlinx.coroutines.delay

@Composable
fun ItemListScreen(
    items: List<Painting>,
    onEdit: (Painting) -> Unit,
    onAdd: () -> Unit,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    onSensors: () -> Unit,
    onMap: () -> Unit,
    isLoading: Boolean,
    error: String?,
    isOnline: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Painting Gallery",
                style = MaterialTheme.typography.headlineMedium
            )

            TextButton(onClick = onLogout) {
                Text("Logout")
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = if (isOnline) "Network: Online" else "Network: Offline",
            color = if (isOnline) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.error
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Painting")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onSensors,
                modifier = Modifier.weight(1f)
            ) {
                Text("Accelerometer")
            }

            OutlinedButton(
                onClick = onMap,
                modifier = Modifier.weight(1f)
            ) {
                Text("Location & Map")
            }
        }

        Spacer(Modifier.height(12.dp))

        when {
            isLoading -> {
                CircularProgressIndicator()
            }

            error != null -> {
                Text(
                    error,
                    color = MaterialTheme.colorScheme.error
                )

                Button(onClick = onRefresh) {
                    Text("Retry")
                }
            }

            items.isEmpty() -> {
                Text("No paintings found.")
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(
                        items = items,
                        key = { _, painting ->
                            painting.id ?: painting.title
                        }
                    ) { index, painting ->

                        var visible by remember {
                            mutableStateOf(false)
                        }

                        LaunchedEffect(painting.id) {
                            delay(index * 150L)
                            visible = true
                        }

                        AnimatedVisibility(
                            visible = visible,
                            enter = fadeIn(
                                animationSpec = tween(700)
                            ) + slideInVertically(
                                animationSpec = tween(700),
                                initialOffsetY = { it }
                            )
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onEdit(painting)
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        painting.title,
                                        style = MaterialTheme.typography.titleLarge
                                    )

                                    Text("Artist: ${painting.artist}")

                                    Text(
                                        "Year: ${painting.year ?: "Unknown"}"
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    Button(
                                        onClick = {
                                            onEdit(painting)
                                        }
                                    ) {
                                        Text("View / Edit")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
