package com.example.composejob.ui.listings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composejob.data.Booking
import com.example.composejob.data.BookingRepository
import com.example.composejob.data.BookingStatus
import com.example.composejob.data.Listing
import com.example.composejob.data.ListingRepository
import com.example.composejob.data.ListingType
import com.example.composejob.data.myId
import com.example.composejob.data.photoUrl
import com.example.composejob.ui.Action
import com.example.composejob.ui.Live
import com.example.composejob.ui.categoryIcon
import com.example.composejob.ui.components.Avatar
import com.example.composejob.ui.components.ConfirmDialog
import com.example.composejob.ui.components.ErrorText
import com.example.composejob.ui.components.Loaded
import com.example.composejob.ui.components.MainButton
import com.example.composejob.ui.components.Message
import com.example.composejob.ui.components.PaintedStatusBar
import com.example.composejob.ui.components.Photo
import com.example.composejob.ui.components.RatingOrNew
import com.example.composejob.ui.components.RoundButton
import com.example.composejob.ui.components.ScreenBar
import com.example.composejob.ui.components.ScreenMargin
import com.example.composejob.ui.components.SecondButton
import com.example.composejob.ui.components.SheetOverlap
import com.example.composejob.ui.components.SheetShape
import com.example.composejob.ui.components.Sign
import com.example.composejob.ui.components.Tag
import com.example.composejob.ui.components.TextInput
import com.example.composejob.ui.formatAgo
import com.example.composejob.ui.formatCedis
import com.example.composejob.ui.theme.containerColors
import com.example.composejob.ui.theme.signColor
import com.example.composejob.ui.theme.textColor
import com.example.composejob.ui.valueOrNull
import kotlinx.coroutines.flow.map

class ListingViewModel(id: String) : ViewModel() {
    val me = myId
    val listing = Live(this) { ListingRepository.watch(id) }

    /** This user's request that hasn't finished, so they don't send it twice. */
    val myBooking = Live(this) {
        BookingRepository.watchMine().map { all ->
            all.firstOrNull {
                it.listingId == id && it.applicantId == me &&
                    it.status in setOf(BookingStatus.PENDING, BookingStatus.ACCEPTED)
            }
        }
    }

    val action = Action(viewModelScope)

    fun send(listing: Listing, message: String, price: String, onSent: () -> Unit) {
        val amount = price.toLongOrNull() ?: 0
        if (amount !in PriceRange) action.error = PriceError
        else action.run(onSent) { BookingRepository.send(listing, message, amount) }
    }

    fun setOpen(listing: Listing, open: Boolean) =
        action.run { ListingRepository.setOpen(listing.id, open) }

    fun delete(listing: Listing, onDeleted: () -> Unit) =
        action.run(onDeleted) { ListingRepository.delete(listing) }
}

@Composable
fun ListingScreen(
    id: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onOpenPerson: (String) -> Unit,
    onChat: (String) -> Unit,
    onSent: () -> Unit,
    onReport: (String) -> Unit,
    viewModel: ListingViewModel = viewModel { ListingViewModel(id) }
) {
    val load by viewModel.listing.state.collectAsStateWithLifecycle()
    val myBooking by viewModel.myBooking.state.collectAsStateWithLifecycle()
    val listing = load.valueOrNull()
    val isMine = listing?.ownerId == viewModel.me
    var isSending by rememberSaveable { mutableStateOf(false) }
    var isDeleting by rememberSaveable { mutableStateOf(false) }

    if (listing == null) {
        Column(Modifier.fillMaxSize()) {
            ScreenBar("", onBack)
            Loaded(load, viewModel.listing::retry) {
                Message("This was deleted", "The person who posted it has taken it down.")
            }
        }
        return
    }

    PaintedStatusBar()
    Scaffold(
        bottomBar = {
            BottomActions(
                listing, isMine, myBooking.valueOrNull(), viewModel,
                onChat = { onChat(listing.ownerId) },
                onSend = { viewModel.action.error = null; isSending = true }
            )
        },
        contentWindowInsets = WindowInsets(0.dp)
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                Pictures(listing)
                Surface(
                    Modifier.fillMaxWidth().offset(y = -SheetOverlap),
                    shape = SheetShape,
                    color = MaterialTheme.colorScheme.background
                ) { Details(listing) { onOpenPerson(listing.ownerId) } }
            }
            // Stays put while the page scrolls
            Row(
                Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RoundButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onBack)
                Spacer(Modifier.weight(1f))
                if (isMine) {
                    RoundButton(Icons.Outlined.Edit, "Edit") { onEdit(id) }
                    RoundButton(Icons.Outlined.DeleteOutline, "Delete") { isDeleting = true }
                } else {
                    RoundButton(Icons.Outlined.Flag, "Report") {
                        onReport("Listing: ${listing.title} ($id)")
                    }
                }
            }
        }
    }

    if (isSending) {
        SendDialog(listing, viewModel, onDismiss = { isSending = false }, onSent = {
            isSending = false
            onSent()
        })
    }
    if (isDeleting) {
        ConfirmDialog(
            "Delete this listing?", "Jobs already agreed stay in your Jobs tab.", "Delete",
            onConfirm = { viewModel.delete(listing, onBack) }, onDismiss = { isDeleting = false },
            isDestructive = true
        )
    }
}

@Composable
private fun Pictures(listing: Listing) {
    if (listing.photos.isEmpty()) {
        Sign(listing.type.signColor, categoryIcon(listing.category), iconSize = 250.dp) {
            Spacer(Modifier.statusBarsPadding().height(220.dp))
        }
        return
    }
    val pager = rememberPagerState { listing.photos.size }
    Box {
        HorizontalPager(pager) { page ->
            Photo(
                photoUrl(listing.photos[page]),
                "Photo ${page + 1} of ${listing.photos.size}",
                Modifier.fillMaxWidth().aspectRatio(1f)
            )
        }
        // Keeps the status bar readable over a bright photo
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(
                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent))
                )
        )
        if (listing.photos.size > 1) {
            Surface(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = ScreenMargin, bottom = SheetOverlap + 14.dp),
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.6f),
                contentColor = Color.White
            ) {
                Text(
                    "${pager.currentPage + 1} of ${listing.photos.size}",
                    Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun Details(listing: Listing, onOpenPerson: () -> Unit) {
    val (container, content) = listing.type.containerColors()
    Column(
        Modifier.padding(horizontal = ScreenMargin).padding(top = 26.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Tag(
                if (listing.type == ListingType.OFFER) "Service" else "Job wanted", container, content
            )
            Tag(
                listing.category,
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.onSurface
            )
            if (!listing.open) {
                Tag("Closed", MaterialTheme.colorScheme.onSurface, MaterialTheme.colorScheme.surface)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(listing.title, style = MaterialTheme.typography.headlineMedium)
            Text(
                formatCedis(listing.priceGhs),
                style = MaterialTheme.typography.displaySmall,
                color = listing.type.textColor()
            )
        }
        OwnerRow(listing, onOpenPerson)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Fact(Icons.Outlined.LocationOn, "City", listing.city)
            Fact(Icons.Outlined.Schedule, "How long it takes", listing.duration)
            Fact(Icons.Outlined.CalendarToday, "Posted", formatAgo(listing.createdAt.toEpochMilliseconds()))
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(listing.description, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun Fact(icon: ImageVector, label: String, value: String) {
    Row(
        Modifier.clearAndSetSemantics { contentDescription = "$label: $value" },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, Modifier.size(22.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun OwnerRow(listing: Listing, onClick: () -> Unit) {
    Surface(
        onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(listing.ownerName, listing.ownerPhoto, 52.dp)
            Column(Modifier.weight(1f)) {
                Text(listing.ownerName, style = MaterialTheme.typography.titleMedium)
                RatingOrNew(listing.ownerRating, listing.ownerReviews)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
        }
    }
}

@Composable
private fun BottomActions(
    listing: Listing,
    isMine: Boolean,
    myBooking: Booking?,
    viewModel: ListingViewModel,
    onChat: () -> Unit,
    onSend: () -> Unit
) {
    Surface(shadowElevation = 8.dp) {
        Column(
            Modifier
                .navigationBarsPadding()
                .padding(horizontal = ScreenMargin, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isMine) {
                ErrorText(viewModel.action.error)
                SecondButton(
                    if (listing.open) "Close to new requests" else "Open to requests again",
                    { viewModel.setOpen(listing, !listing.open) },
                    enabled = !viewModel.action.isRunning
                )
                return@Column
            }
            val isOffer = listing.type == ListingType.OFFER
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondButton("Message", onChat, Modifier.weight(1f))
                MainButton(
                    when {
                        myBooking?.status == BookingStatus.ACCEPTED -> "Agreed"
                        myBooking != null -> if (isOffer) "Request sent" else "Applied"
                        !listing.open -> "Closed"
                        isOffer -> "Request"
                        else -> "Apply"
                    },
                    onSend,
                    Modifier.weight(1f),
                    enabled = listing.open && myBooking == null,
                    colors = if (isOffer) ButtonDefaults.buttonColors() else ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    )
                )
            }
        }
    }
}

@Composable
private fun SendDialog(
    listing: Listing,
    viewModel: ListingViewModel,
    onDismiss: () -> Unit,
    onSent: () -> Unit
) {
    var message by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("${listing.priceGhs}") }
    val isOffer = listing.type == ListingType.OFFER
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isOffer) "Request this service" else "Apply for this job") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextInput(
                    price, { price = it.filter { char -> char in '0'..'9' } },
                    if (isOffer) "What you'll pay" else "Your price",
                    prefix = "GH₵ ", maxLength = 7, type = KeyboardType.Number
                )
                TextInput(
                    message, { message = it }, "Message",
                    placeholder = if (isOffer) "What you need, where and when"
                    else "Your experience and when you can start",
                    maxLength = 1000, minLines = 3
                )
                ErrorText(viewModel.action.error)
            }
        },
        confirmButton = {
            TextButton(
                { viewModel.send(listing, message, price, onSent) },
                enabled = !viewModel.action.isRunning
            ) { Text(if (isOffer) "Send request" else "Send application") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}
