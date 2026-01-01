package com.example.composejob.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.composejob.richtexteditor.RichTextEditorWithToolbar
import com.example.composejob.richtexteditor.RichTextState
import com.example.composejob.viewmodels.ServiceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceForm(
    viewModel: ServiceViewModel,
    titlePrefix: String,
    buttonText: String,
    onSubmit: () -> Unit
) {
    val categoryName = arrayOf(
        "Select a Service Category",
        "Business & Finance",
        "Caregivers & Helps",
        "Cars & Mechanics"
    )
    var expanded by remember { mutableStateOf(false) }
    val richTextState = remember { RichTextState() }

    // Sync richTextState with viewModel.description
    LaunchedEffect(richTextState.text.value) {
        viewModel.description = richTextState.text.value.toString()
    }

    val multiplePhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(),
        onResult = { uris -> viewModel.onImageSelected(uris) }
    )

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text("Title", style = MaterialTheme.typography.titleMedium)
            TextField(
                value = titlePrefix + viewModel.title,
                onValueChange = { if (it.startsWith(titlePrefix)) viewModel.title = it.removePrefix(titlePrefix) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Enter title") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Category", style = MaterialTheme.typography.titleMedium)
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                TextField(
                    value = viewModel.selectedCategory,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    categoryName.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category) },
                            onClick = {
                                viewModel.selectedCategory = category
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Description", style = MaterialTheme.typography.titleMedium)
            RichTextEditorWithToolbar(state = richTextState)

            Spacer(modifier = Modifier.height(16.dp))

            Text("Pictures / Images (Optional)", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                ElevatedButton(onClick = { 
                    multiplePhotoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) 
                }) {
                    Icon(Icons.Default.AddPhotoAlternate, null)
                    Text("From Gallery")
                }
            }

            if (viewModel.selectedImageUris.isNotEmpty()) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    viewModel.selectedImageUris.forEach { uri ->
                        AsyncImage(
                            model = uri,
                            contentDescription = null,
                            modifier = Modifier.size(100.dp).padding(4.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Amount", style = MaterialTheme.typography.titleMedium)
            TextField(
                value = "GH₵ " + viewModel.amount,
                onValueChange = { if (it.startsWith("GH₵ ")) viewModel.amount = it.removePrefix("GH₵ ") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Enter amount") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Completion Time (Hours)", style = MaterialTheme.typography.titleMedium)
            TextField(
                value = viewModel.completionTime,
                onValueChange = { viewModel.completionTime = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Enter hours") }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.isSubmitting
            ) {
                if (viewModel.isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(buttonText)
                }
            }
        }
    }
}
