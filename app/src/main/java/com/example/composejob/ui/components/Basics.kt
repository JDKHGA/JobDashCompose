package com.example.composejob.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.composejob.data.Picture
import com.example.composejob.data.photoUrl
import com.example.composejob.data.userMessage
import com.example.composejob.ui.Load
import com.example.composejob.ui.theme.StarYellow

val ScreenMargin = 20.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenBar(title: String, onBack: (() -> Unit)? = null, actions: @Composable () -> Unit = {}) {
    TopAppBar(
        title = {
            // The bar's own margin is narrower than the rest of the screen's
            Text(
                title,
                style = MaterialTheme.typography.run { if (onBack == null) headlineMedium else titleLarge },
                modifier = if (onBack == null) Modifier.padding(start = 4.dp) else Modifier,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        },
        actions = { actions() }
    )
}

@Composable
fun MainButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isBusy: Boolean = false,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors()
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        enabled = enabled && !isBusy,
        shape = MaterialTheme.shapes.medium,
        colors = colors
    ) {
        if (isBusy) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
        else Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@Composable
fun SecondButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@Composable
fun ErrorText(message: String?, modifier: Modifier = Modifier) {
    if (message == null) return
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer
    ) {
        Text(message, Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
    }
}

/** Shows [content] once the data has loaded, and a way to try again if it doesn't. */
@Composable
fun <T> Loaded(
    load: Load<T>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit
) {
    when (load) {
        is Load.Ready -> content(load.value)
        Load.Loading -> Box(modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        is Load.Failed -> Message(
            title = "Couldn't load this",
            text = load.error.userMessage(),
            modifier = modifier,
            action = "Try again",
            onAction = onRetry
        )
    }
}

/** For a screen with nothing else to show. */
@Composable
fun Message(
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    action: String? = null,
    onAction: () -> Unit = {}
) {
    Column(
        modifier.fillMaxSize().padding(horizontal = 36.dp, vertical = 48.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (icon != null) {
            Box(
                Modifier
                    .size(88.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                Alignment.Center
            ) {
                Icon(
                    icon, null, Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.size(20.dp))
        }
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.size(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(Modifier.size(20.dp))
            Button(onClick = onAction, shape = MaterialTheme.shapes.medium) { Text(action) }
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirm: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(
                onClick = { onDismiss(); onConfirm() },
                colors = if (isDestructive) {
                    ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                } else ButtonDefaults.textButtonColors()
            ) { Text(confirm) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Go back") } }
    )
}

/** @param model an address, or a JPEG's bytes */
@Composable
fun Photo(model: Any?, description: String?, modifier: Modifier = Modifier) {
    AsyncImage(
        model,
        description,
        modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentScale = ContentScale.Crop
    )
}

/**
 * A profile picture, or the person's initials. Their name is always shown beside it.
 * @param photo where the photo is stored
 */
@Composable
fun Avatar(name: String?, photo: String?, size: Dp, modifier: Modifier = Modifier) =
    Avatar(name, photo?.let { Picture.Stored(it) }, size, modifier)

@Composable
fun Avatar(name: String?, photo: Picture?, size: Dp, modifier: Modifier = Modifier) {
    val shape = modifier.size(size).clip(CircleShape)
    when (photo) {
        is Picture.Stored -> Photo(photoUrl(photo.path), null, shape)
        is Picture.Picked -> Photo(photo.jpeg, null, shape)
        null -> Box(
            shape.background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                name.orEmpty().split(' ').filter { it.isNotEmpty() }
                    .let { listOfNotNull(it.firstOrNull(), it.drop(1).lastOrNull()) }
                    .joinToString("") { it.take(1) }.uppercase(),
                Modifier.clearAndSetSemantics {},
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = (size.value * 0.36f).sp)
            )
        }
    }
}

@Composable
fun RatingText(average: Double, count: Int, modifier: Modifier = Modifier) {
    val number = String.format(java.util.Locale.UK, "%.1f", average)
    Row(
        modifier.clearAndSetSemantics {
            contentDescription = "Rated $number out of 5 by $count ${if (count == 1) "client" else "clients"}"
        },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Star, null, Modifier.size(18.dp), tint = StarYellow)
        Spacer(Modifier.width(4.dp))
        Text("$number ($count)", style = MaterialTheme.typography.titleSmall)
    }
}

/** What to show for someone's rating when they may not have one yet. */
@Composable
fun RatingOrNew(average: Double?, count: Int) {
    if (average != null) RatingText(average, count)
    else Text(
        "No reviews yet", style = MaterialTheme.typography.bodyMedium
    )
}

/** For a button over a photo or painted sign. */
@Composable
fun RoundButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Surface(
        onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 3.dp
    ) {
        Box(Modifier.size(46.dp), Alignment.Center) { Icon(icon, description) }
    }
}

/** A coloured label such as a job's status. */
@Composable
fun Tag(
    text: String,
    container: Color,
    content: Color
) {
    Surface(shape = MaterialTheme.shapes.extraSmall, color = container, contentColor = content) {
        Text(
            text,
            Modifier.padding(PaddingValues(horizontal = 8.dp, vertical = 3.dp)),
            style = MaterialTheme.typography.labelMedium
        )
    }
}
