package com.example.composejob.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.composejob.data.AccountRepository
import com.example.composejob.ui.theme.StarYellow

/** A scrolling form that stays clear of the keyboard. */
@Composable
fun FormScreen(title: String, onBack: (() -> Unit)?, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(topBar = { ScreenBar(title, onBack) }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = ScreenMargin, end = ScreenMargin, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            content = content
        )
    }
}

@Composable
private fun Labelled(label: String, modifier: Modifier, field: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        // Screen readers hear it from the field itself
        Text(label, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.labelLarge)
        field()
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    unfocusedBorderColor = Color.Transparent,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
)

/** Stops accepting text at [maxLength], which matches the limits in supabase/migrations. */
@Composable
fun TextInput(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    help: String? = null,
    prefix: String? = null,
    icon: ImageVector? = null,
    maxLength: Int = 80,
    minLines: Int = 1,
    type: KeyboardType = KeyboardType.Text,
    autofill: ContentType? = null,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
    imeAction: ImeAction = if (minLines > 1) ImeAction.Default else ImeAction.Next
) = Labelled(label, modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.take(maxLength)) },
        modifier = Modifier.fillMaxWidth().semantics {
            contentDescription = label
            if (autofill != null) contentType = autofill
        },
        placeholder = placeholder?.let { { Text(it) } },
        supportingText = help?.let { { Text(it) } },
        prefix = prefix?.let { { Text(it) } },
        leadingIcon = icon?.let { { Icon(it, null) } },
        singleLine = minLines == 1,
        minLines = minLines,
        shape = MaterialTheme.shapes.medium,
        colors = fieldColors(),
        keyboardOptions = KeyboardOptions(
            keyboardType = type,
            capitalization = if (type == KeyboardType.Text) capitalization else KeyboardCapitalization.None,
            imeAction = imeAction
        )
    )
}

@Composable
fun EmailInput(value: String, onChange: (String) -> Unit, label: String = "Email") = TextInput(
    value, { onChange(it.trim()) }, label,
    placeholder = "ama@example.com", icon = Icons.Outlined.MailOutline, maxLength = 254,
    type = KeyboardType.Email, autofill = ContentType.EmailAddress
)

/** @param isNew a password being chosen, which the phone can suggest and save */
@Composable
fun PasswordInput(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    isNew: Boolean = false,
    onDone: (() -> Unit)? = null
) = Labelled(label, Modifier) {
    var isVisible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().semantics {
            contentDescription = label
            contentType = if (isNew) ContentType.NewPassword else ContentType.Password
        },
        supportingText = if (isNew) ({ PasswordHelp(value) }) else null,
        leadingIcon = { Icon(Icons.Outlined.Lock, null) },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        colors = fieldColors(),
        visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { isVisible = !isVisible }) {
                Icon(
                    if (isVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (isVisible) "Hide password" else "Show password"
                )
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = if (onDone != null) ImeAction.Done else ImeAction.Next
        ),
        keyboardActions = KeyboardActions(onDone = { onDone?.invoke() })
    )
}

@Composable
private fun PasswordHelp(password: String) {
    val isLongEnough = password.length >= AccountRepository.MinPasswordLength
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLongEnough) {
            Icon(Icons.Filled.CheckCircle, null, Modifier.size(16.dp), MaterialTheme.colorScheme.primary)
        }
        Text(
            if (isLongEnough) "Long enough"
            else "At least ${AccountRepository.MinPasswordLength} characters"
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectInput(
    value: String,
    options: Collection<String>,
    onSelect: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) = Labelled(label, modifier) {
    var isOpen by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(isOpen, { isOpen = it }) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            placeholder = { Text("Choose") },
            leadingIcon = icon?.let { { Icon(it, null) } },
            shape = MaterialTheme.shapes.medium,
            colors = fieldColors(),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(isOpen) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .semantics { contentDescription = label }
        )
        ExposedDropdownMenu(isOpen, { isOpen = false }, shape = MaterialTheme.shapes.medium) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, style = MaterialTheme.typography.bodyLarge) },
                    onClick = { onSelect(option); isOpen = false }
                )
            }
        }
    }
}

/**
 * Two or three choices side by side.
 * @param onSign for use on a painted header
 */
@Composable
fun <T> Switcher(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    onSign: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .background(
                if (onSign) Color.Black.copy(alpha = 0.22f) else colors.surfaceVariant,
                MaterialTheme.shapes.medium
            )
            .padding(4.dp)
            .selectableGroup()
    ) {
        options.forEach { (option, label) ->
            val isSelected = option == selected
            val background by animateColorAsState(
                when {
                    !isSelected -> Color.Transparent
                    onSign -> Color.White
                    else -> colors.primary
                }
            )
            Box(
                Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.small)
                    .background(background)
                    .selectable(isSelected, role = Role.Tab) { onSelect(option) }
                    .heightIn(min = 44.dp)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                Alignment.Center
            ) {
                Text(
                    label,
                    color = when {
                        onSign -> if (isSelected) Color(0xFF14181F) else Color.White
                        else -> if (isSelected) colors.onPrimary else colors.onSurface
                    },
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun StarInput(rating: Int, onRate: (Int) -> Unit) {
    Row {
        for (star in 1..5) {
            IconButton(onClick = { onRate(star) }) {
                Icon(
                    modifier = Modifier.size(34.dp),
                    imageVector =
                    if (star <= rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = if (star == 1) "1 star" else "$star stars",
                    tint = StarYellow
                )
            }
        }
    }
}
