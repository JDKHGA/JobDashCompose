package com.example.composejob.ui.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composejob.data.AccountRepository
import com.example.composejob.data.BookingRepository
import com.example.composejob.data.DeletedAccount
import com.example.composejob.data.Listing
import com.example.composejob.data.ListingRepository
import com.example.composejob.data.Profile
import com.example.composejob.data.Review
import com.example.composejob.data.myId
import com.example.composejob.ui.Live
import com.example.composejob.ui.components.ListingRow
import com.example.composejob.ui.components.Loaded
import com.example.composejob.ui.components.MainButton
import com.example.composejob.ui.components.Message
import com.example.composejob.ui.components.PaintedStatusBar
import com.example.composejob.ui.components.RatingOrNew
import com.example.composejob.ui.components.RoundButton
import com.example.composejob.ui.components.ScreenBar
import com.example.composejob.ui.components.ScreenMargin
import com.example.composejob.ui.components.SheetOverlap
import com.example.composejob.ui.components.SheetShape
import com.example.composejob.ui.formatAgo
import com.example.composejob.ui.theme.StarYellow
import com.example.composejob.ui.valueOrNull
import kotlinx.coroutines.flow.combine

data class PersonData(val profile: Profile?, val reviews: List<Review>, val listings: List<Listing>)

class PersonViewModel(id: String) : ViewModel() {
    val isMe = id == myId
    val person = Live(this) {
        combine(
            AccountRepository.watchProfile(id),
            BookingRepository.watchReviewsOf(id),
            ListingRepository.watchByOwner(id)
        ) { profile, reviews, listings -> PersonData(profile, reviews, listings.filter { it.open }) }
    }
}

@Composable
fun PersonScreen(
    id: String,
    onBack: () -> Unit,
    onOpenListing: (String) -> Unit,
    onChat: (String) -> Unit,
    onReport: (String) -> Unit,
    viewModel: PersonViewModel = viewModel { PersonViewModel(id) }
) {
    val load by viewModel.person.state.collectAsStateWithLifecycle()
    val data = load.valueOrNull()
    val profile = data?.profile
    if (profile == null) {
        Column(Modifier.fillMaxSize()) {
            ScreenBar("", onBack)
            Loaded(load, viewModel.person::retry) {
                Message("This account was deleted", "Their listings have gone too.")
            }
        }
        return
    }

    PaintedStatusBar()
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = WindowInsets.navigationBars.asPaddingValues()
        ) {
            item {
                PersonSign(profile, hasBar = true) {
                    RatingOrNew(
                        data.reviews.map { it.rating }.average().takeIf { data.reviews.isNotEmpty() },
                        data.reviews.size
                    )
                }
            }
            item { Introduction(profile, if (viewModel.isMe) null else ({ onChat(id) })) }
            if (data.listings.isNotEmpty()) {
                item { Heading("Listings") }
                items(data.listings, key = { it.id }) {
                    ListingRow(it, { onOpenListing(it.id) }, showOwner = false)
                }
            }
            item { Heading("Reviews") }
            if (data.reviews.isEmpty()) {
                item {
                    Text(
                        "Clients can leave a review when a job is done.",
                        Modifier.padding(horizontal = ScreenMargin),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(data.reviews, key = { it.bookingId }) { ReviewItem(it) }
        }
        Row(
            Modifier.statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            RoundButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onBack)
            Spacer(Modifier.weight(1f))
            if (!viewModel.isMe) {
                RoundButton(Icons.Outlined.Flag, "Report") { onReport("Person: ${profile.name} ($id)") }
            }
        }
    }
}

@Composable
private fun Introduction(profile: Profile, onChat: (() -> Unit)?) {
    // Reaches up over the sign, and takes that much less space itself
    Surface(
        Modifier.fillMaxWidth().layout { measurable, constraints ->
            val sheet = measurable.measure(constraints)
            val overlap = SheetOverlap.roundToPx()
            layout(sheet.width, sheet.height - overlap) { sheet.place(0, -overlap) }
        },
        shape = SheetShape,
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            Modifier.padding(horizontal = ScreenMargin).padding(top = 26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (profile.bio.isNotEmpty()) Text(profile.bio, style = MaterialTheme.typography.bodyLarge)
            if (onChat != null) MainButton("Message ${profile.firstName}", onChat)
        }
    }
}

@Composable
private fun Heading(text: String) {
    Text(
        text,
        Modifier.padding(horizontal = ScreenMargin).padding(top = 20.dp, bottom = 8.dp),
        style = MaterialTheme.typography.titleLarge
    )
}

@Composable
private fun ReviewItem(review: Review) {
    Column(
        Modifier.padding(horizontal = ScreenMargin, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(Modifier.clearAndSetSemantics { contentDescription = "${review.rating} out of 5 stars" }) {
            for (star in 1..5) {
                Icon(
                    if (star <= review.rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    null, Modifier.size(20.dp), StarYellow
                )
            }
        }
        if (review.comment.isNotEmpty()) Text(review.comment, style = MaterialTheme.typography.bodyLarge)
        Text(
            listOf(
                review.clientName ?: DeletedAccount,
                review.listingTitle,
                formatAgo(review.createdAt.toEpochMilliseconds())
            ).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

class MyListingsViewModel : ViewModel() {
    val listings = Live(this) { ListingRepository.watchByOwner(myId) }
}

@Composable
fun MyListingsScreen(
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
    onPost: () -> Unit,
    viewModel: MyListingsViewModel = viewModel()
) {
    val load by viewModel.listings.state.collectAsStateWithLifecycle()
    Scaffold(topBar = { ScreenBar("My listings", onBack) }) { padding ->
        Loaded(load, viewModel.listings::retry, Modifier.padding(padding)) { listings ->
            if (listings.isEmpty()) {
                Message(
                    "Nothing posted yet", "Offer a service, or post a job you need done.",
                    icon = Icons.Outlined.ViewAgenda, action = "New listing", onAction = onPost
                )
            } else {
                LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                    items(listings, key = { it.id }) { ListingRow(it, { onOpen(it.id) }, showOwner = false) }
                }
            }
        }
    }
}
