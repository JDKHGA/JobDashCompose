package com.example.composejob.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composejob.data.AccountRepository
import com.example.composejob.ui.Action
import com.example.composejob.ui.components.EmailInput
import com.example.composejob.ui.components.ErrorText
import com.example.composejob.ui.components.MainButton
import com.example.composejob.ui.components.PasswordInput
import com.example.composejob.ui.components.SecondButton
import com.example.composejob.ui.components.SignFormScreen
import com.example.composejob.ui.components.TextInput
import com.example.composejob.ui.theme.SignBlue
import com.example.composejob.ui.theme.SignRed

private const val PasswordTooShort =
    "Choose a password with at least ${AccountRepository.MinPasswordLength} characters."

// The app moves on by itself once the user is logged in.
class AuthViewModel : ViewModel() {
    val submit = Action(viewModelScope)
    val reset = Action(viewModelScope)

    /** Where a new user has to open the link we sent. Null until they've signed up. */
    var unconfirmedEmail by mutableStateOf<String?>(null)
        private set

    fun logIn(email: String, password: String) {
        if (email.isBlank() || password.isEmpty()) {
            submit.error = "Enter your email and password."
        } else submit.run { AccountRepository.logIn(email, password) }
    }

    fun signUp(firstName: String, lastName: String, email: String, password: String) {
        submit.error = when {
            firstName.isBlank() || lastName.isBlank() -> "Enter your first and last name."
            email.isBlank() -> "Enter your email."
            password.length < AccountRepository.MinPasswordLength -> PasswordTooShort
            else -> return submit.run {
                if (!AccountRepository.signUp(firstName, lastName, email, password)) {
                    unconfirmedEmail = email.trim()
                }
            }
        }
    }

    fun resend(email: String, onSent: () -> Unit) =
        reset.run(onSent) { AccountRepository.resendConfirmation(email) }

    fun sendReset(email: String, onSent: () -> Unit) {
        if (email.isBlank()) reset.error = "Enter your email."
        else reset.run(onSent) { AccountRepository.sendPasswordReset(email) }
    }

    fun setNewPassword(password: String) {
        if (password.length < AccountRepository.MinPasswordLength) submit.error = PasswordTooShort
        else submit.run { AccountRepository.setNewPassword(password) }
    }

    fun logOut() = submit.run { AccountRepository.logOut() }
}

@Composable
fun LoginScreen(onBack: () -> Unit, onSignUp: () -> Unit, viewModel: AuthViewModel = viewModel()) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var isResetting by rememberSaveable { mutableStateOf(false) }
    val linkMessage by AccountRepository.linkMessage.collectAsStateWithLifecycle()
    val submit = { viewModel.logIn(email, password) }

    SignFormScreen(
        SignBlue, Icons.Filled.Storefront, "Welcome back", "Log in to carry on.", onBack
    ) {
        linkMessage?.let { Notice(it) }
        EmailInput(email, { email = it })
        Column {
            PasswordInput(password, { password = it }, "Password", onDone = submit)
            TextButton({ isResetting = true }, Modifier.align(Alignment.End)) {
                Text("Forgot your password?", style = MaterialTheme.typography.labelLarge)
            }
        }
        ErrorText(viewModel.submit.error)
        MainButton("Log in", submit, isBusy = viewModel.submit.isRunning)
        OtherChoice("New to JobDash?", "Create an account", onSignUp)
    }
    if (isResetting) {
        ResetDialog(email, { email = it }, viewModel, onDismiss = { isResetting = false })
    }
}

@Composable
fun SignUpScreen(onBack: () -> Unit, onLogIn: () -> Unit, viewModel: AuthViewModel = viewModel()) {
    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val submit = { viewModel.signUp(firstName, lastName, email, password) }

    viewModel.unconfirmedEmail?.let {
        ConfirmEmailScreen(it, onLogIn = { viewModel.logIn(it, password) }, onBack, viewModel)
        return
    }
    SignFormScreen(
        SignRed, Icons.Filled.Handyman, "Join JobDash",
        "One account to hire people and find work.", onBack
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextInput(
                firstName, { firstName = it }, "First name", Modifier.weight(1f),
                placeholder = "Ama", maxLength = 50, autofill = ContentType.PersonFirstName,
                capitalization = KeyboardCapitalization.Words
            )
            TextInput(
                lastName, { lastName = it }, "Last name", Modifier.weight(1f),
                placeholder = "Mensah", maxLength = 50, autofill = ContentType.PersonLastName,
                capitalization = KeyboardCapitalization.Words
            )
        }
        EmailInput(email, { email = it })
        PasswordInput(password, { password = it }, "Password", isNew = true, onDone = submit)
        ErrorText(viewModel.submit.error)
        MainButton("Create account", submit, isBusy = viewModel.submit.isRunning)
        OtherChoice("Already have an account?", "Log in", onLogIn)
    }
}

@Composable
private fun ConfirmEmailScreen(
    email: String,
    onLogIn: () -> Unit,
    onBack: () -> Unit,
    viewModel: AuthViewModel
) {
    var isResent by rememberSaveable { mutableStateOf(false) }
    SignFormScreen(
        SignBlue, Icons.Filled.MarkEmailUnread, "Check your email",
        "We sent a link to $email. Open it to finish creating your account.", onBack
    ) {
        if (isResent) Notice("We've sent it again.")
        ErrorText(viewModel.submit.error ?: viewModel.reset.error)
        MainButton("I've opened the link", onLogIn, isBusy = viewModel.submit.isRunning)
        SecondButton(
            "Send it again", { viewModel.resend(email) { isResent = true } },
            enabled = !viewModel.reset.isRunning
        )
        Text(
            "Can't find it? Look in your spam folder.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** For someone who has opened a password reset link. */
@Composable
fun NewPasswordScreen(viewModel: AuthViewModel = viewModel()) {
    var password by rememberSaveable { mutableStateOf("") }
    val submit = { viewModel.setNewPassword(password) }
    SignFormScreen(
        SignBlue, Icons.Filled.Key, "Choose a new password",
        "You'll use it with ${AccountRepository.email}.", onBack = null
    ) {
        PasswordInput(password, { password = it }, "New password", isNew = true, onDone = submit)
        ErrorText(viewModel.submit.error)
        MainButton("Save password", submit, isBusy = viewModel.submit.isRunning)
        SecondButton("Log out", viewModel::logOut, enabled = !viewModel.submit.isRunning)
    }
}

@Composable
private fun ResetDialog(
    email: String,
    onEmailChange: (String) -> Unit,
    viewModel: AuthViewModel,
    onDismiss: () -> Unit
) {
    var isSent by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isSent) "Check your email" else "Reset your password") },
        text = {
            if (isSent) {
                Text("If $email has an account, we've sent it a link for choosing a new password.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("We'll email you a link for choosing a new one.")
                    EmailInput(email, onEmailChange)
                    ErrorText(viewModel.reset.error)
                }
            }
        },
        confirmButton = {
            if (isSent) TextButton(onDismiss) { Text("Done") }
            else TextButton(
                { viewModel.sendReset(email) { isSent = true } },
                enabled = !viewModel.reset.isRunning
            ) { Text("Send link") }
        },
        dismissButton = { if (!isSent) TextButton(onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ColumnScope.OtherChoice(question: String, action: String, onClick: () -> Unit) {
    Row(
        Modifier.align(Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            question,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(onClick) { Text(action, style = MaterialTheme.typography.labelLarge) }
    }
}

@Composable
private fun Notice(text: String) {
    Surface(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer
    ) { Text(text, Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium) }
}
