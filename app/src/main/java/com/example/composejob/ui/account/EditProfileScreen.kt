package com.example.composejob.ui.account

import android.app.Application
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composejob.data.AccountRepository
import com.example.composejob.data.Cities
import com.example.composejob.data.Picture
import com.example.composejob.data.Profile
import com.example.composejob.data.readProfilePhoto
import com.example.composejob.ui.Action
import com.example.composejob.ui.components.Avatar
import com.example.composejob.ui.components.ErrorText
import com.example.composejob.ui.components.FormScreen
import com.example.composejob.ui.components.MainButton
import com.example.composejob.ui.components.SelectInput
import com.example.composejob.ui.components.SignFormScreen
import com.example.composejob.ui.components.TextInput
import com.example.composejob.ui.theme.SignBlue

class EditProfileViewModel(application: Application, profile: Profile?) : AndroidViewModel(application) {
    private val signUpName = AccountRepository.signUpName()
    private val oldPhoto = profile?.photo

    var firstName by mutableStateOf(profile?.firstName ?: signUpName.first)
    var lastName by mutableStateOf(profile?.lastName ?: signUpName.second)
    var city by mutableStateOf(profile?.city.orEmpty())
    var bio by mutableStateOf(profile?.bio.orEmpty())
    var photo by mutableStateOf<Picture?>(oldPhoto?.let { Picture.Stored(it) })

    val save = Action(viewModelScope)
    val pickPhoto = Action(viewModelScope)

    fun setPhoto(uri: Uri) = pickPhoto.run { photo = readProfilePhoto(getApplication(), uri) }

    fun save(onDone: () -> Unit) {
        save.error = when {
            firstName.isBlank() || lastName.isBlank() -> "Enter your first and last name."
            city.isEmpty() -> "Choose your city."
            else -> return save.run(onDone) {
                AccountRepository.saveProfile(firstName, lastName, city, bio, photo, oldPhoto)
            }
        }
    }

    fun logOut() = save.run { AccountRepository.logOut() }
}

/** @param profile null for someone who has just signed up */
@Composable
fun EditProfileScreen(
    profile: Profile?,
    onDone: () -> Unit,
    onBack: (() -> Unit)? = null,
    viewModel: EditProfileViewModel = viewModel(key = "profile-${AccountRepository.email}") {
        EditProfileViewModel(checkNotNull(this[APPLICATION_KEY]), profile)
    }
) {
    if (profile != null) {
        FormScreen("Edit profile", onBack) {
            ProfileFields(viewModel)
            MainButton("Save", { viewModel.save(onDone) }, isBusy = viewModel.save.isRunning)
        }
        return
    }
    SignFormScreen(
        SignBlue, Icons.Filled.Handyman, "Almost there",
        "This is what people see when you post or apply.", onBack = null
    ) {
        ProfileFields(viewModel)
        MainButton(
            "Start using JobDash", { viewModel.save(onDone) }, isBusy = viewModel.save.isRunning
        )
        TextButton(viewModel::logOut, Modifier.align(Alignment.CenterHorizontally)) {
            Text("Log out", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ProfileFields(viewModel: EditProfileViewModel) {
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) viewModel.setPhoto(uri)
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar("${viewModel.firstName} ${viewModel.lastName}", viewModel.photo, 88.dp)
        Column {
            TextButton({ picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }) {
                Text(
                    if (viewModel.photo == null) "Add a photo" else "Change photo",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            if (viewModel.photo != null) {
                TextButton({ viewModel.photo = null }) { Text("Remove photo") }
            }
        }
    }
    if (viewModel.pickPhoto.error != null) ErrorText("Couldn't open that photo. Try another one.")
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TextInput(
            viewModel.firstName, { viewModel.firstName = it }, "First name", Modifier.weight(1f),
            maxLength = 50, capitalization = KeyboardCapitalization.Words
        )
        TextInput(
            viewModel.lastName, { viewModel.lastName = it }, "Last name", Modifier.weight(1f),
            maxLength = 50, capitalization = KeyboardCapitalization.Words
        )
    }
    SelectInput(
        viewModel.city, Cities, { viewModel.city = it }, "City", icon = Icons.Outlined.LocationOn
    )
    TextInput(
        viewModel.bio, { viewModel.bio = it }, "About you (optional)",
        placeholder = "Your trade, experience and the areas you cover", maxLength = 500, minLines = 3
    )
    ErrorText(viewModel.save.error)
}
