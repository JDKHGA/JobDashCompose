package com.example.composejob.screens.Account

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.composejob.firebase.addIdentityDetailsToFirestore
import com.example.composejob.models.IdentityDetails
import com.example.composejob.ui.theme.DarkSlateBlue
import com.example.composejob.ui.theme.PaleBlue
import java.io.File


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdentityScreen(navController: NavController) {

    var userInput by remember { mutableStateOf("") }
    var userInput2 by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    val context = LocalContext.current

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

    fun saveIdentityDetails() {
        val identityDetails = IdentityDetails(
            fullName = userInput,
            nationalIdOrPassportNo = userInput2,
            imageUris = selectedImageUris.map { it.toString() }
        )
        addIdentityDetailsToFirestore(identityDetails, onSuccess = {
            // Handle success
        }, onFailure = { e ->
            // Handle failure
        })
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(color = PaleBlue)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            IdentityHeader()
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn {
                item {
                    TextField(
                        value = userInput,
                        onValueChange = { userInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Full Name", fontSize = 10.sp)
                        },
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
                        text = "Your name will have to match the name on your payment account",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp),
                        fontWeight = FontWeight.Light,
                    )
                    Spacer(modifier = Modifier.height(30.dp))
                    TextField(
                        value = userInput2,
                        onValueChange = { userInput2 = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nation ID or Passport No. ", fontSize = 10.sp) },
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
                        text = "Example GHA-XXXXXXXXX-X",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp),
                        fontWeight = FontWeight.Light,
                    )
                    Spacer(modifier = Modifier.height(40.dp))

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

                        ElevatedButton(onClick = {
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
                    Spacer(modifier = Modifier.height(60.dp))

                    ElevatedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { saveIdentityDetails() }
                    ) {
                        Text(text = "Update Identity Details")
                    }
                }
            }
        }
    }
}

@Composable
fun IdentityHeader() {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 5.dp)
        ) {
            IconButton(
                onClick = { }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = DarkSlateBlue
                )
            }
            Spacer(modifier = Modifier.width(40.dp))
            Text(
                text = "Identity Settings",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = DarkSlateBlue,
            )
        }
    }
}
