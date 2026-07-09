package com.example.nexora.features.document.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LinkSubmissionDialog(
    title: String = "Submit Document Link",
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit // title, url
) {
    var documentTitle by remember { mutableStateOf("") }
    var documentUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = documentTitle,
                    onValueChange = { documentTitle = it },
                    label = { Text("Document Title") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = documentUrl,
                    onValueChange = { documentUrl = it },
                    label = { Text("Google Drive / External URL") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    if (documentTitle.isNotBlank() && documentUrl.isNotBlank()) {
                        onSubmit(documentTitle, documentUrl) 
                    }
                },
                enabled = documentTitle.isNotBlank() && documentUrl.isNotBlank()
            ) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
