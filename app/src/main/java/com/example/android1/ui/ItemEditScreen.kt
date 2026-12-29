
package com.example.android1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.android1.model.Painting

@Composable
fun ItemEditScreen(
    item: Painting,
    onSave: (Painting) -> Unit,
    onCancel: () -> Unit,
    isSaving: Boolean,
    error: String?
) {
    var title by remember(item.id) {
        mutableStateOf(item.title)
    }

    var artist by remember(item.id) {
        mutableStateOf(item.artist)
    }

    var year by remember(item.id) {
        mutableStateOf(item.year?.toString() ?: "")
    }

    var estimatedValue by remember(item.id) {
        mutableStateOf(item.estimatedValue?.toString() ?: "")
    }

    var validationError by remember(item.id) {
        mutableStateOf<String?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Edit Painting",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving,
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = artist,
            onValueChange = { artist = it },
            label = { Text("Artist") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving,
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = year,
            onValueChange = { year = it },
            label = { Text("Year") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving,
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = estimatedValue,
            onValueChange = { estimatedValue = it },
            label = { Text("Estimated Value") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving,
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        val displayedError = error ?: validationError

        if (displayedError != null) {
            Text(
                text = displayedError,
                color = MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        Button(
            onClick = {
                val parsedYear = year.toIntOrNull()
                val parsedValue = estimatedValue.toDoubleOrNull()

                when {
                    title.isBlank() ->
                        validationError = "Title cannot be empty."

                    artist.isBlank() ->
                        validationError = "Artist cannot be empty."

                    parsedYear == null ->
                        validationError = "Enter a valid year."

                    estimatedValue.isNotBlank() && parsedValue == null ->
                        validationError = "Enter a valid estimated value."

                    else -> {
                        validationError = null

                        onSave(
                            item.copy(
                                title = title,
                                artist = artist,
                                year = parsedYear,
                                estimatedValue = parsedValue
                            )
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Save")
            }
        }

        TextButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving
        ) {
            Text("Cancel")
        }
    }
}
