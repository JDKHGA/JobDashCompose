package com.example.composejob.ui.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composejob.data.AccountRepository
import com.example.composejob.data.FeedbackRepository
import com.example.composejob.ui.Action
import com.example.composejob.ui.components.ConfirmDialog
import com.example.composejob.ui.components.EmailInput
import com.example.composejob.ui.components.ErrorText
import com.example.composejob.ui.components.FormScreen
import com.example.composejob.ui.components.MainButton
import com.example.composejob.ui.components.PasswordInput
import com.example.composejob.ui.components.TextInput

class LoginDetailsViewModel : ViewModel() {
    val changePassword = Action(viewModelScope)
    val changeEmail = Action(viewModelScope)
    val delete = Action(viewModelScope)

    fun changePassword(current: String, new: String, onDone: () -> Unit) {
        changePassword.error = when {
            current.isEmpty() -> "Enter your current password."
            new.length < AccountRepository.MinPasswordLength ->
                "Choose a password with at least ${AccountRepository.MinPasswordLength} characters."
            else -> return changePassword.run(onDone) { AccountRepository.changePassword(current, new) }
        }
    }

    fun changeEmail(password: String, email: String, onDone: () -> Unit) {
        changeEmail.error = when {
            email.isBlank() -> "Enter your new email."
            password.isEmpty() -> "Enter your password."
            else -> return changeEmail.run(onDone) { AccountRepository.changeEmail(password, email) }
        }
    }

    // The app goes back to the welcome screen by itself
    fun deleteAccount(password: String) = delete.run { AccountRepository.deleteAccount(password) }
}

@Composable
fun LoginDetailsScreen(onBack: () -> Unit, viewModel: LoginDetailsViewModel = viewModel()) {
    FormScreen("Email, password and account", onBack) {
        PasswordSection(viewModel)
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        EmailSection(viewModel)
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        DeleteSection(viewModel)
    }
}

@Composable
private fun PasswordSection(viewModel: LoginDetailsViewModel) {
    var current by rememberSaveable { mutableStateOf("") }
    var new by rememberSaveable { mutableStateOf("") }
    var isDone by rememberSaveable { mutableStateOf(false) }
    Heading("Change your password")
    PasswordInput(current, { current = it; isDone = false }, "Current password")
    PasswordInput(new, { new = it; isDone = false }, "New password", isNew = true)
    ErrorText(viewModel.changePassword.error)
    if (isDone) DoneText("Your password has been changed.")
    MainButton(
        "Change password",
        { viewModel.changePassword(current, new) { current = ""; new = ""; isDone = true } },
        isBusy = viewModel.changePassword.isRunning
    )
}

@Composable
private fun EmailSection(viewModel: LoginDetailsViewModel) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var sentTo by rememberSaveable { mutableStateOf<String?>(null) }
    Heading("Change your email")
    Body("You log in with ${AccountRepository.email}.")
    EmailInput(email, { email = it }, "New email")
    PasswordInput(password, { password = it }, "Password")
    ErrorText(viewModel.changeEmail.error)
    sentTo?.let { DoneText("We've sent links to your old address and $it. Open both to finish the change.") }
    MainButton(
        "Change email",
        { viewModel.changeEmail(password, email) { sentTo = email; email = ""; password = "" } },
        isBusy = viewModel.changeEmail.isRunning
    )
}

@Composable
private fun DeleteSection(viewModel: LoginDetailsViewModel) {
    var password by rememberSaveable { mutableStateOf("") }
    var isConfirming by rememberSaveable { mutableStateOf(false) }
    Heading("Delete your account")
    Body(
        "This deletes your login, profile, photos, listings and the reviews of you. People you've dealt with keep their " +
            "jobs and chats with you, without your name."
    )
    PasswordInput(password, { password = it }, "Password")
    ErrorText(viewModel.delete.error)
    MainButton(
        "Delete account",
        {
            if (password.isEmpty()) viewModel.delete.error = "Enter your password."
            else isConfirming = true
        },
        isBusy = viewModel.delete.isRunning,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError
        )
    )
    if (isConfirming) {
        ConfirmDialog(
            "Delete your account?", "You can't undo this.", "Delete account",
            onConfirm = { viewModel.deleteAccount(password) }, onDismiss = { isConfirming = false },
            isDestructive = true
        )
    }
}

class ReportViewModel : ViewModel() {
    val send = Action(viewModelScope)

    fun send(about: String?, message: String, onSent: () -> Unit) {
        if (message.isBlank()) send.error = "Tell us what happened."
        else send.run(onSent) { FeedbackRepository.send(about ?: "The app", message) }
    }
}

/** @param about the listing or person being reported, or null for a problem with the app */
@Composable
fun ReportScreen(about: String?, onBack: () -> Unit, viewModel: ReportViewModel = viewModel()) {
    var message by rememberSaveable { mutableStateOf("") }
    var isSent by rememberSaveable { mutableStateOf(false) }
    FormScreen("Report a problem", onBack) {
        if (isSent) {
            DoneText("Thank you. Your report has been sent.")
            MainButton("Done", onBack)
            return@FormScreen
        }
        // The id at the end only matters to whoever reads the report
        if (about != null) Body(about.substringBeforeLast(" ("))
        TextInput(message, { message = it }, "What happened?", maxLength = 2000, minLines = 6)
        ErrorText(viewModel.send.error)
        MainButton(
            "Send report",
            { viewModel.send(about, message) { isSent = true } },
            isBusy = viewModel.send.isRunning
        )
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    FormScreen("Staying safe and your data", onBack) {
        Heading("Staying safe")
        Body("JobDash introduces people to each other. We don't check anyone's identity or skills.")
        Body("Read someone's reviews, and agree the work and the price in a chat before they start.")
        Body("JobDash doesn't handle payments. Be wary of anyone who wants full payment in advance.")
        Body("Report a listing or person with the flag at the top of their page.")
        Heading("Your data")
        Body(
            "Anyone with a JobDash account can see your name, photo, city, description, listings " +
                "and reviews. Photos can also be opened by anyone who has their web address."
        )
        Body("Other people never see your email. In the app, only you and the other person can see " +
                "your chats and jobs.")
        Body("You can delete your account at any time under Email, password and account.")
    }
}

@Composable
private fun Heading(text: String) = Text(text, style = MaterialTheme.typography.titleLarge)

@Composable
private fun Body(text: String) = Text(
    text,
    style = MaterialTheme.typography.bodyLarge,
    color = MaterialTheme.colorScheme.onSurfaceVariant
)

@Composable
private fun DoneText(text: String) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.Center) {
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
