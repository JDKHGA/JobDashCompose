package com.example.composejob.ui.account

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.OutlinedFlag
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composejob.data.AccountRepository
import com.example.composejob.data.Profile
import com.example.composejob.ui.Action
import com.example.composejob.ui.components.Avatar
import com.example.composejob.ui.components.ConfirmDialog
import com.example.composejob.ui.components.PaintedStatusBar
import com.example.composejob.ui.components.ScreenMargin
import com.example.composejob.ui.components.SheetOverlap
import com.example.composejob.ui.components.SheetShape
import com.example.composejob.ui.components.Sign
import com.example.composejob.ui.theme.SignBlue

class AccountViewModel : ViewModel() {
    val logOut = Action(viewModelScope)
    fun logOut() = logOut.run { AccountRepository.logOut() }
}

/** @param onOpen takes a route */
@Composable
fun AccountScreen(
    profile: Profile,
    onOpen: (String) -> Unit,
    viewModel: AccountViewModel = viewModel()
) {
    var isLoggingOut by rememberSaveable { mutableStateOf(false) }
    PaintedStatusBar()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PersonSign(profile) {
            Text(AccountRepository.email, style = MaterialTheme.typography.bodyMedium)
        }
        Surface(
            Modifier.fillMaxWidth().offset(y = -SheetOverlap),
            shape = SheetShape,
            color = MaterialTheme.colorScheme.background
        ) {
            Column(Modifier.padding(top = 16.dp)) {
                Option(Icons.Outlined.ViewAgenda, "My listings") { onOpen("myListings") }
                Option(Icons.Outlined.PersonOutline, "Edit profile") { onOpen("profile") }
                Option(Icons.Outlined.StarOutline, "My public page and reviews") {
                    onOpen("person/${profile.id}")
                }
                Option(Icons.Outlined.Key, "Email, password and account") { onOpen("login") }
                HorizontalDivider(
                    Modifier.padding(horizontal = ScreenMargin, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Option(Icons.Outlined.OutlinedFlag, "Report a problem") { onOpen("report") }
                Option(Icons.Outlined.Info, "Staying safe and your data") { onOpen("about") }
                Option(Icons.AutoMirrored.Outlined.Logout, "Log out", opensScreen = false) {
                    isLoggingOut = true
                }
            }
        }
    }
    if (isLoggingOut) {
        ConfirmDialog(
            "Log out?", "You'll need your password to log in again.", "Log out",
            onConfirm = viewModel::logOut, onDismiss = { isLoggingOut = false }
        )
    }
}

/**
 * Someone's picture and name on a painted sign, for a page about them.
 * @param hasBar leaves room for buttons along the top
 */
@Composable
fun PersonSign(profile: Profile, hasBar: Boolean = false, details: @Composable () -> Unit) {
    Sign(SignBlue, Icons.Filled.Handyman) {
        Row(
            Modifier
                .statusBarsPadding()
                .padding(horizontal = ScreenMargin)
                .padding(top = if (hasBar) 66.dp else 28.dp, bottom = SheetOverlap + 26.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(
                profile.name, profile.photo, 80.dp, Modifier.border(3.dp, Color.White, CircleShape)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(profile.name, style = MaterialTheme.typography.headlineMedium)
                Text(profile.city, style = MaterialTheme.typography.bodyLarge)
                details()
            }
        }
    }
}

@Composable
private fun Option(icon: ImageVector, text: String, opensScreen: Boolean = true, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = ScreenMargin, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(42.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.small),
            Alignment.Center
        ) {
            Icon(icon, null, Modifier.size(22.dp), MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        if (opensScreen) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
