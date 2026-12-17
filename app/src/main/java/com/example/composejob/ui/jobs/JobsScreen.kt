package com.example.composejob.ui.jobs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composejob.data.Booking
import com.example.composejob.data.BookingRepository
import com.example.composejob.data.BookingStatus
import com.example.composejob.data.DeletedAccount
import com.example.composejob.data.myId
import com.example.composejob.ui.Action
import com.example.composejob.ui.Live
import com.example.composejob.ui.components.Avatar
import com.example.composejob.ui.components.ConfirmDialog
import com.example.composejob.ui.components.ErrorText
import com.example.composejob.ui.components.Loaded
import com.example.composejob.ui.components.MainButton
import com.example.composejob.ui.components.Message
import com.example.composejob.ui.components.ScreenBar
import com.example.composejob.ui.components.ScreenMargin
import com.example.composejob.ui.components.SecondButton
import com.example.composejob.ui.components.StarInput
import com.example.composejob.ui.components.Switcher
import com.example.composejob.ui.components.Tag
import com.example.composejob.ui.components.TextInput
import com.example.composejob.ui.formatCedis
import com.example.composejob.ui.theme.textColor

class JobsViewModel : ViewModel() {
    val me = myId
    val jobs = Live(this) { BookingRepository.watchMine() }
    val action = Action(viewModelScope)

    fun setStatus(booking: Booking, status: BookingStatus) =
        action.run { BookingRepository.setStatus(booking.id, status) }

    fun review(booking: Booking, rating: Int, comment: String, onDone: () -> Unit) {
        if (rating == 0) action.error = "Choose from 1 to 5 stars."
        else action.run(onDone) { BookingRepository.review(booking.id, rating, comment) }
    }
}

private enum class Side { WORKING, HIRING }

@Composable
fun JobsScreen(
    onOpenListing: (String) -> Unit,
    onOpenPerson: (String) -> Unit,
    onChat: (String) -> Unit,
    onBrowse: () -> Unit,
    viewModel: JobsViewModel = viewModel()
) {
    val load by viewModel.jobs.state.collectAsStateWithLifecycle()
    var chosenSide by rememberSaveable { mutableStateOf<Side?>(null) }
    var reviewing by remember { mutableStateOf<Booking?>(null) }

    Scaffold(topBar = { ScreenBar("Jobs") }) { padding ->
        Loaded(load, viewModel.jobs::retry, Modifier.padding(padding)) { bookings ->
            val me = viewModel.me
            // Opens on the side with the latest news
            val side = chosenSide
                ?: if (bookings.firstOrNull()?.workerId == me) Side.WORKING else Side.HIRING
            val shown = bookings
                .filter { (if (side == Side.WORKING) it.workerId else it.clientId) == me }
                .sortedBy { it.status.order }

            Column(Modifier.fillMaxSize().padding(padding)) {
                Switcher(
                    listOf(Side.HIRING to "I'm hiring", Side.WORKING to "I'm working"),
                    side,
                    { chosenSide = it },
                    Modifier.padding(horizontal = ScreenMargin).padding(bottom = 8.dp)
                )
                if (reviewing == null) {
                    ErrorText(viewModel.action.error, Modifier.padding(horizontal = ScreenMargin))
                }
                if (shown.isEmpty()) {
                    Message(
                        if (side == Side.HIRING) "You haven't hired anyone yet" else "No work yet",
                        if (side == Side.HIRING) "Request a service, or post a job and let people apply."
                        else "Apply for a job, or offer a service and wait for requests.",
                        icon = Icons.Outlined.WorkOutline, action = "Browse", onAction = onBrowse
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(ScreenMargin, 8.dp, ScreenMargin, 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(shown, key = { it.id }) { booking ->
                            BookingCard(
                                booking, me,
                                needsReview = booking.status == BookingStatus.COMPLETED &&
                                    booking.clientId == me && !booking.reviewed,
                                isBusy = viewModel.action.isRunning,
                                onStatus = { viewModel.setStatus(booking, it) },
                                onReview = { viewModel.action.error = null; reviewing = booking },
                                onOpenListing = booking.listingId?.let { { onOpenListing(it) } },
                                onOpenPerson = { onOpenPerson(booking.otherId(me)) },
                                onChat = { onChat(booking.otherId(me)) }
                            )
                        }
                    }
                }
            }
        }
    }
    reviewing?.let { booking ->
        ReviewDialog(booking, viewModel, onDismiss = { viewModel.action.error = null; reviewing = null })
    }
}

/** Waiting for an answer first, finished last. */
private val BookingStatus.order: Int
    get() = when (this) {
        BookingStatus.PENDING -> 0
        BookingStatus.ACCEPTED -> 1
        else -> 2
    }

@Composable
private fun BookingCard(
    booking: Booking,
    me: String,
    needsReview: Boolean,
    isBusy: Boolean,
    onStatus: (BookingStatus) -> Unit,
    onReview: () -> Unit,
    onOpenListing: (() -> Unit)?,
    onOpenPerson: () -> Unit,
    onChat: () -> Unit
) {
    val firstName = booking.otherName?.substringBefore(' ')
    val isOwner = booking.ownerId == me
    val isWorker = booking.workerId == me
    var isCancelling by rememberSaveable { mutableStateOf(false) }
    var isCompleting by rememberSaveable { mutableStateOf(false) }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f).clickable(enabled = onOpenListing != null) { onOpenListing?.invoke() }) {
                    Text(booking.listingTitle, style = MaterialTheme.typography.titleMedium)
                    Text(
                        formatCedis(booking.priceGhs),
                        style = MaterialTheme.typography.titleLarge,
                        color = booking.listingType.textColor()
                    )
                }
                StatusTag(booking.status, isOwner)
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(enabled = booking.otherName != null, onClick = onOpenPerson),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Avatar(booking.otherName, booking.otherPhoto, 42.dp)
                Column {
                    Text(booking.otherName ?: DeletedAccount, style = MaterialTheme.typography.titleSmall)
                    Text(
                        if (isWorker) "Client" else "Doing the work",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (booking.message.isNotEmpty()) {
                Text(booking.message, style = MaterialTheme.typography.bodyMedium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val half = Modifier.weight(1f)
                when (booking.status) {
                    BookingStatus.PENDING -> if (isOwner) {
                        SecondButton("Decline", { onStatus(BookingStatus.DECLINED) }, half, !isBusy)
                        MainButton("Accept", { onStatus(BookingStatus.ACCEPTED) }, half, enabled = !isBusy)
                    } else {
                        SecondButton("Cancel", { isCancelling = true }, half, !isBusy)
                        SecondButton("Message", onChat, half)
                    }
                    BookingStatus.ACCEPTED -> {
                        if (isWorker) SecondButton("Cancel", { isCancelling = true }, half, !isBusy)
                        else MainButton("Mark as done", { isCompleting = true }, half, enabled = !isBusy)
                        SecondButton("Message", onChat, half)
                    }
                    BookingStatus.COMPLETED ->
                        if (needsReview) MainButton("Leave a review", onReview, half)
                    else -> Unit
                }
            }
            when {
                booking.status == BookingStatus.PENDING && isOwner ->
                    TextButton(onChat) { Text("Message ${firstName ?: "them"} first") }
                booking.status == BookingStatus.ACCEPTED && !isWorker ->
                    TextButton({ isCancelling = true }, enabled = !isBusy) { Text("Cancel this job") }
            }
        }
    }

    if (isCancelling) {
        ConfirmDialog(
            "Cancel this job?", "You can't undo this.", "Cancel job",
            onConfirm = { onStatus(BookingStatus.CANCELLED) }, onDismiss = { isCancelling = false },
            isDestructive = true
        )
    }
    if (isCompleting) {
        ConfirmDialog(
            "Is the job done?",
            "Only confirm once the work is finished. JobDash doesn't handle payments, so pay " +
                "${firstName ?: "the worker"} directly.",
            "Yes, it's done",
            onConfirm = { onStatus(BookingStatus.COMPLETED) }, onDismiss = { isCompleting = false }
        )
    }
}

@Composable
private fun StatusTag(status: BookingStatus, isOwner: Boolean) {
    val colors = MaterialTheme.colorScheme
    when (status) {
        BookingStatus.PENDING ->
            if (isOwner) Tag("Needs your answer", colors.tertiaryContainer, colors.onTertiaryContainer)
            else Tag("Waiting", colors.surfaceContainerHighest, colors.onSurface)
        BookingStatus.ACCEPTED -> Tag("Agreed", colors.primaryContainer, colors.onPrimaryContainer)
        BookingStatus.DECLINED -> Tag("Declined", colors.surfaceContainerHighest, colors.onSurface)
        BookingStatus.CANCELLED -> Tag("Cancelled", colors.surfaceContainerHighest, colors.onSurface)
        BookingStatus.COMPLETED -> Tag("Done", colors.surfaceContainerHighest, colors.onSurface)
    }
}

@Composable
private fun ReviewDialog(booking: Booking, viewModel: JobsViewModel, onDismiss: () -> Unit) {
    var rating by rememberSaveable { mutableIntStateOf(0) }
    var comment by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("How was it?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Everyone can see your review, and you can't change it later.")
                StarInput(rating) { rating = it }
                TextInput(comment, { comment = it }, "Comment (optional)", maxLength = 1000, minLines = 3)
                ErrorText(viewModel.action.error)
            }
        },
        confirmButton = {
            TextButton(
                { viewModel.review(booking, rating, comment, onDismiss) },
                enabled = !viewModel.action.isRunning
            ) { Text("Post review") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}
