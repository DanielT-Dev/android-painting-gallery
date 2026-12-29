
package com.example.android1.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.android1.model.Painting

@Composable
fun AddItemScreen(
    onSave: (Painting) -> Unit,
    onCancel: () -> Unit,
    isSaving: Boolean,
    error: String?
) {
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var estimatedValue by remember { mutableStateOf("") }

    var validationError by remember {
        mutableStateOf<String?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Add Painting",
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
                            Painting(
                                id = 0,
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
