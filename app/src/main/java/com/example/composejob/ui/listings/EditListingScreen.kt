package com.example.composejob.ui.listings

import android.app.Application
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composejob.data.Cities
import com.example.composejob.data.Durations
import com.example.composejob.data.Listing
import com.example.composejob.data.ListingDraft
import com.example.composejob.data.ListingRepository
import com.example.composejob.data.ListingType
import com.example.composejob.data.Picture
import com.example.composejob.data.readPhoto
import com.example.composejob.data.smallPhotoUrl
import com.example.composejob.ui.Action
import com.example.composejob.ui.Categories
import com.example.composejob.ui.components.ErrorText
import com.example.composejob.ui.components.FormScreen
import com.example.composejob.ui.components.MainButton
import com.example.composejob.ui.components.Message
import com.example.composejob.ui.components.Photo
import com.example.composejob.ui.components.ScreenBar
import com.example.composejob.ui.components.SelectInput
import com.example.composejob.ui.components.Switcher
import com.example.composejob.ui.components.TextInput

// The database has the same limits
internal val PriceRange = 1L..1_000_000L
internal const val PriceError = "Enter a price from GH₵ 1 to GH₵ 1,000,000."

class EditListingViewModel(
    application: Application,
    private val id: String?,
    startType: ListingType,
    startCity: String
) : AndroidViewModel(application) {
    var type by mutableStateOf(startType)
    var title by mutableStateOf("")
    var category by mutableStateOf("")
    var description by mutableStateOf("")
    var price by mutableStateOf("")
    var duration by mutableStateOf("")
    var city by mutableStateOf(startCity)
    val photos = mutableStateListOf<Picture>()
    private var old: Listing? = null

    /** False until an existing listing's details are filled in */
    var isReady by mutableStateOf(id == null)
        private set

    val load = Action(viewModelScope)
    val save = Action(viewModelScope)
    val addPhotos = Action(viewModelScope)

    init {
        if (id != null) load(id)
    }

    fun load(id: String) = load.run {
        val listing = checkNotNull(ListingRepository.get(id))
        old = listing
        type = listing.type
        title = listing.title
        category = listing.category
        description = listing.description
        price = "${listing.priceGhs}"
        duration = listing.duration
        city = listing.city
        photos.clear()
        photos.addAll(listing.photos.map { Picture.Stored(it) })
        isReady = true
    }

    fun addPhotos(uris: List<Uri>) = addPhotos.run {
        uris.take(ListingRepository.MaxPhotos - photos.size).forEach {
            photos.add(readPhoto(getApplication(), it))
        }
    }

    fun save(onSaved: () -> Unit) {
        val amount = price.toLongOrNull() ?: 0
        save.error = when {
            title.isBlank() -> "Add a title."
            category.isEmpty() -> "Choose a category."
            description.isBlank() -> "Add a description."
            amount !in PriceRange -> PriceError
            duration.isEmpty() -> "Choose how long it takes."
            city.isEmpty() -> "Choose a city."
            else -> return save.run(onSaved) {
                ListingRepository.save(
                    ListingDraft(
                        type, title, category, description, amount, duration, city,
                        photos.toList(), open = old?.open ?: true
                    ),
                    old
                )
            }
        }
    }
}

@Composable
fun EditListingScreen(
    id: String?,
    type: String?,
    city: String,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: EditListingViewModel = viewModel {
        EditListingViewModel(
            checkNotNull(this[APPLICATION_KEY]), id,
            ListingType.entries.find { it.name == type } ?: ListingType.OFFER, city
        )
    }
) {
    val barTitle = if (id == null) "New listing" else "Edit listing"
    if (!viewModel.isReady) {
        Column(Modifier.fillMaxSize()) {
            ScreenBar(barTitle, onBack)
            viewModel.load.error?.let {
                Message("Couldn't load this", it, action = "Try again", onAction = {
                    viewModel.load(checkNotNull(id))
                })
            }
        }
        return
    }

    val isOffer = viewModel.type == ListingType.OFFER
    FormScreen(barTitle, onBack) {
        if (id == null) {
            Switcher(
                listOf(ListingType.OFFER to "I offer a service", ListingType.REQUEST to "I need a job done"),
                viewModel.type,
                { viewModel.type = it }
            )
        }
        TextInput(
            viewModel.title, { viewModel.title = it }, "Title",
            placeholder = if (isOffer) "Kitchen and bathroom plumbing" else "Fix a leaking kitchen sink"
        )
        SelectInput(viewModel.category, Categories.keys, { viewModel.category = it }, "Category")
        TextInput(
            viewModel.description, { viewModel.description = it }, "Description",
            placeholder = if (isOffer) "What you do, and what the price covers"
            else "What needs doing, and when",
            maxLength = 2000, minLines = 4
        )
        TextInput(
            viewModel.price, { viewModel.price = it.filter { char -> char in '0'..'9' } },
            if (isOffer) "Price" else "Budget",
            prefix = "GH₵ ", help = "People can suggest a different amount.",
            maxLength = 7, type = KeyboardType.Number
        )
        SelectInput(viewModel.duration, Durations, { viewModel.duration = it }, "How long it takes")
        SelectInput(viewModel.city, Cities, { viewModel.city = it }, "City")
        PhotoPicker(viewModel)
        ErrorText(viewModel.save.error)
        MainButton(
            if (id == null) "Post" else "Save",
            { viewModel.save(onSaved) },
            isBusy = viewModel.save.isRunning,
            enabled = !viewModel.addPhotos.isRunning
        )
    }
}

@Composable
private fun PhotoPicker(viewModel: EditListingViewModel) {
    val picker = rememberLauncherForActivityResult(
        PickMultipleVisualMedia(ListingRepository.MaxPhotos)
    ) { viewModel.addPhotos(it) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "Photos (up to ${ListingRepository.MaxPhotos})",
            style = MaterialTheme.typography.labelLarge
        )
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val shape = MaterialTheme.shapes.medium
            viewModel.photos.forEachIndexed { index, photo ->
                Box {
                    Photo(
                        when (photo) {
                            is Picture.Stored -> smallPhotoUrl(photo.path)
                            is Picture.Picked -> photo.jpeg
                        },
                        "Photo ${index + 1}", Modifier.size(112.dp).clip(shape)
                    )
                    FilledIconButton(
                        { viewModel.photos.remove(photo) },
                        Modifier.align(Alignment.TopEnd).padding(4.dp).size(32.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) { Icon(Icons.Filled.Close, "Remove photo ${index + 1}", Modifier.size(18.dp)) }
                }
            }
            if (viewModel.photos.size < ListingRepository.MaxPhotos) {
                Surface(
                    onClick = { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
                    enabled = !viewModel.addPhotos.isRunning,
                    modifier = Modifier.size(112.dp),
                    shape = shape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (viewModel.addPhotos.isRunning) CircularProgressIndicator(Modifier.size(28.dp))
                        else Icon(Icons.Outlined.AddAPhoto, "Add photos")
                    }
                }
            }
        }
        if (viewModel.addPhotos.error != null) ErrorText("Couldn't open that photo. Try another one.")
    }
}
