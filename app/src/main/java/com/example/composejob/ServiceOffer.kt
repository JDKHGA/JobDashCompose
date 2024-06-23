package com.example.composejob

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.composejob.ui.theme.Mako
import com.google.firebase.auth.FirebaseAuth
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddServiceScreen(navController: NavController) {
    var userInput by remember { mutableStateOf("") }
    val fixedText = "I will "
    val fixedText2 = "GH₵ "
    var amountInput by remember { mutableStateOf("") }
    var completionTimeInput by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    val context = LocalContext.current
    val categoryName = arrayOf(
        "Select a Service Category",
        "Business & Finance",
        "Caregivers & Helps",
        "Cars & Mechanics"
    )
    val selectedCategoryName = remember {
        mutableStateOf(categoryName[0])
    }
    val expanded = remember { mutableStateOf(false) }
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    val richTextState = remember { RichTextState() }


    val multiplePhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(),
        onResult = { uris ->
            selectedImageUris = uris
        }
    )

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { success ->
            if (success) {
                selectedImageUri?.let {
                    selectedImageUris = selectedImageUris + it
                }
            }
        }
    )


    fun createImageUri(context: Context): Uri? {
        val imageFile = File(context.filesDir, "camera_image_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "com.example.composejob.fileprovider", imageFile)
    }

    LazyColumn {
        item {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Title",
                        modifier = Modifier.padding(bottom = 8.dp),
                        fontSize = 16.sp,
                        style = TextStyle(
                            fontFamily = Mako
                        )
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    TextField(
                        value = fixedText + userInput,
                        onValueChange = { newValue ->
                            if (newValue.startsWith(fixedText)) {
                                userInput = newValue.removePrefix(fixedText)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.textFieldColors(
                            disabledTextColor = Color.Gray,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            containerColor = Color.Transparent,
                            cursorColor = Color.Black,
                            focusedIndicatorColor = Color.Black,
                            unfocusedIndicatorColor = Color.Gray
                        ),
                        singleLine = true,
                        placeholder = {
                            Text("enter your text", color = Color.Gray, fontSize = 16.sp)
                        }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Category",
                        modifier = Modifier.padding(bottom = 8.dp),
                        fontSize = 16.sp,
                        style = TextStyle(
                            fontFamily = Mako
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    ExposedDropdownMenuBox(
                        expanded = expanded.value,
                        onExpandedChange = { expanded.value = !expanded.value }
                    ) {
                        TextField(
                            value = selectedCategoryName.value,
                            onValueChange = { },
                            readOnly = true,
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded.value)
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            colors = TextFieldDefaults.textFieldColors(
                                focusedIndicatorColor = Color.Black,
                                unfocusedIndicatorColor = Color.Gray,
                                containerColor = Color.Transparent // Set background to transparent
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = expanded.value,
                            onDismissRequest = { expanded.value = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            categoryName.forEach {
                                DropdownMenuItem(
                                    text = { Text(text = it) },
                                    onClick = {
                                        selectedCategoryName.value = it
                                        expanded.value = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Description",
                        fontSize = 16.sp,
                        modifier = Modifier.padding(bottom = 8.dp),
                        style = TextStyle(
                            fontFamily = Mako
                        )
                    )

                    RichTextEditorWithToolbar(state = richTextState)

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Describe your service offer. Please be specific about what you're offering.",
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 8.dp),
                        fontWeight = FontWeight.Light,
                        style = TextStyle(
                            fontFamily = Mako
                        )
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Pictures / Images (Optional) ",
                        fontSize = 16.sp,
                        modifier = Modifier.padding(bottom = 8.dp),
                        style = TextStyle(
                            fontFamily = Mako
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                    ) {
                        ElevatedButton(onClick = {
                            multiplePhotoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Add Photo Icon"
                            )
                            Text(text = "From Gallery")
                        }

                        OutlinedButton(onClick = {
                            val uri = createImageUri(context)
                            if (uri != null) {
                                selectedImageUri = uri
                                takePictureLauncher.launch(uri)
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Camera Icon"
                            )
                            Spacer(modifier = Modifier.width(2.dp))

                            Text(text = "From Camera")
                        }
                    }

                    if (selectedImageUris.isNotEmpty()) {
                        selectedImageUris.forEach { uri ->
                            AsyncImage(
                                model = uri,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(120.dp)
                                    .padding(vertical = 8.dp),

                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Amount ",
                        fontSize = 16.sp,
                        modifier = Modifier.padding(bottom = 8.dp),
                        style = TextStyle(
                            fontFamily = Mako
                        )
                    )

                    TextField(
                        value = fixedText2 + amountInput,
                        onValueChange = { newValue ->
                            if (newValue.startsWith(fixedText2)) {
                                amountInput = newValue.removePrefix(fixedText2)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.textFieldColors(
                            disabledTextColor = Color.Gray,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            containerColor = Color.Transparent,
                            cursorColor = Color.Black,
                            focusedIndicatorColor = Color.Black,
                            unfocusedIndicatorColor = Color.Gray
                        ),
                        singleLine = true,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "How much you're willing to charge.",
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 8.dp),
                        fontWeight = FontWeight.Light,
                        style = TextStyle(
                            fontFamily = Mako
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Completion time in hours",
                        fontSize = 16.sp,
                        modifier = Modifier.padding(bottom = 8.dp),
                        style = TextStyle(
                            fontFamily = Mako
                        )
                    )

                    TextField(
                        value = completionTimeInput,
                        onValueChange = { completionTimeInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.textFieldColors(
                            disabledTextColor = Color.Gray,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            containerColor = Color.Transparent,
                            cursorColor = Color.Black,
                            focusedIndicatorColor = Color.Black,
                            unfocusedIndicatorColor = Color.Gray
                        ),
                        singleLine = true,
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    ElevatedButton(
                        modifier = Modifier.fillMaxSize(),
                        onClick = {
                            if (selectedImageUris.isNotEmpty() && userInput.isNotEmpty() && amountInput.isNotEmpty() && completionTimeInput.isNotEmpty()) {
                                val serviceOffer = ServiceOffer(
                                    title = (fixedText + userInput),
                                    category = selectedCategoryName.value,
                                    description = richTextState.text.value.toString(),
                                    images = selectedImageUris.map { it.toString() },
                                    amount = fixedText2 + amountInput,
                                    completionTime = completionTimeInput,
                                    userId = currentUserId
                                )
                                addServiceOfferToFirestore(serviceOffer,
                                    onSuccess = {
                                        Toast.makeText(
                                            context,
                                            "Service offer added successfully!",
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                        navController.navigate("job_card")
                                    },
                                    onFailure = { e ->
                                        Toast.makeText(
                                            context,
                                            "Error adding service offer: $e",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            } else {
                                Toast.makeText(
                                    context,
                                    "Please fill in all the required fields",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    ) {
                        Text(text = "Add Service Offer")
                    }

                }
            }
        }
    }
}
