package com.example.composejob.ui.listings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Plumbing
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composejob.data.Cities
import com.example.composejob.data.Listing
import com.example.composejob.data.ListingRepository
import com.example.composejob.data.ListingType
import com.example.composejob.ui.Categories
import com.example.composejob.ui.Live
import com.example.composejob.ui.components.ListingRow
import com.example.composejob.ui.components.Loaded
import com.example.composejob.ui.components.Message
import com.example.composejob.ui.components.PaintedStatusBar
import com.example.composejob.ui.components.ScreenMargin
import com.example.composejob.ui.components.Sign
import com.example.composejob.ui.components.Switcher
import com.example.composejob.ui.theme.SignBlue
import com.example.composejob.ui.theme.containerColors
import com.example.composejob.ui.theme.signColor

class BrowseViewModel : ViewModel() {
    val listings = Live(this) { ListingRepository.watchOpen() }
}

private const val AllCities = "All cities"

@Composable
fun BrowseScreen(
    city: String,
    onOpen: (String) -> Unit,
    onPost: (ListingType) -> Unit,
    viewModel: BrowseViewModel = viewModel()
) {
    val load by viewModel.listings.state.collectAsStateWithLifecycle()
    var type by rememberSaveable { mutableStateOf(ListingType.OFFER) }
    var search by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    // Starts wide, so a new user in a quiet city doesn't find an empty app
    var chosenCity by rememberSaveable { mutableStateOf(AllCities) }

    PaintedStatusBar()
    Scaffold(
        floatingActionButton = {
            val color by animateColorAsState(type.signColor)
            ExtendedFloatingActionButton(
                onClick = { onPost(type) },
                shape = MaterialTheme.shapes.medium,
                containerColor = color,
                contentColor = Color.White,
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text(if (type == ListingType.OFFER) "Offer a service" else "Post a job") }
            )
        },
        contentWindowInsets = WindowInsets(0.dp)
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Header(type, { type = it }, search, { search = it }) {
                CityMenu(chosenCity, home = city, onChoose = { chosenCity = it })
            }
            CategoryPicker(type, category, { category = it })
            Loaded(load, viewModel.listings::retry) { listings ->
                val shown = remember(listings, type, search, category, chosenCity) {
                    listings.filter {
                        it.type == type &&
                            (category == null || it.category == category) &&
                            (chosenCity == AllCities || it.city == chosenCity) &&
                            it.matches(search)
                    }
                }
                if (shown.isEmpty()) {
                    val isFiltered = search.isNotBlank() || category != null || chosenCity != AllCities
                    NothingFound(type, isFiltered, onClear = {
                        search = ""; category = null; chosenCity = AllCities
                    })
                } else {
                    LazyColumn(contentPadding = PaddingValues(top = 6.dp, bottom = 96.dp)) {
                        items(shown, key = { it.id }) {
                            ListingRow(it, { onOpen(it.id) }, Modifier.animateItem())
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(
    type: ListingType,
    onType: (ListingType) -> Unit,
    search: String,
    onSearch: (String) -> Unit,
    cityMenu: @Composable () -> Unit
) {
    Sign(
        type.signColor,
        if (type == ListingType.OFFER) Icons.Filled.Plumbing else Icons.Filled.ContentCut
    ) {
        Column(
            Modifier
                .statusBarsPadding()
                .padding(horizontal = ScreenMargin)
                .padding(top = 4.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("JobDash", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
                cityMenu()
            }
            Switcher(
                listOf(ListingType.OFFER to "Services", ListingType.REQUEST to "Jobs wanted"),
                type, onType, onSign = true
            )
            SearchField(search, onSearch, if (type == ListingType.OFFER) "What do you need done?" else "What work do you do?")
        }
    }
}

private fun Listing.matches(search: String): Boolean =
    search.trim().split(' ').all { word ->
        title.contains(word, true) || category.contains(word, true) || description.contains(word, true)
    }

@Composable
private fun NothingFound(
    type: ListingType,
    isFiltered: Boolean,
    onClear: () -> Unit
) {
    if (isFiltered) {
        Message(
            "Nothing matches", "Try another word, category or city.",
            icon = Icons.Outlined.SearchOff, action = "Clear filters", onAction = onClear
        )
    } else if (type == ListingType.OFFER) {
        Message(
            "No services yet", "Be the first to offer your skills.",
            icon = Icons.Outlined.Storefront
        )
    } else {
        Message(
            "No jobs posted yet", "Need something done? Post it and let people apply.",
            icon = Icons.Outlined.WorkOutline
        )
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit, placeholder: String) {
    // White in both themes, like the rest of the sign
    val ink = Color(0xFF14181F)
    val faint = Color(0xFF565D69)
    TextField(
        value,
        onChange,
        Modifier.fillMaxWidth().semantics { contentDescription = "Search" },
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Outlined.Search, null) },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton({ onChange("") }) { Icon(Icons.Filled.Close, "Clear search") }
            }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { defaultKeyboardAction(ImeAction.Done) }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = ink,
            unfocusedTextColor = ink,
            cursorColor = SignBlue,
            focusedPlaceholderColor = faint,
            unfocusedPlaceholderColor = faint,
            focusedLeadingIconColor = faint,
            unfocusedLeadingIconColor = faint,
            focusedTrailingIconColor = faint,
            unfocusedTrailingIconColor = faint
        )
    )
}

@Composable
private fun CategoryPicker(type: ListingType, selected: String?, onSelect: (String?) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(Categories.toList(), key = { it.first }) { (name, icon) ->
            val isSelected = name == selected
            val (container, content) = type.containerColors()
            val background by animateColorAsState(if (isSelected) type.signColor else container)
            Column(
                Modifier
                    .width(84.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .selectable(isSelected, role = Role.Button) { onSelect(if (isSelected) null else name) }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    Modifier.size(56.dp).background(background, MaterialTheme.shapes.large),
                    Alignment.Center
                ) {
                    Icon(icon, null, Modifier.size(26.dp), if (isSelected) Color.White else content)
                }
                Text(
                    name,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CityMenu(selected: String, home: String, onChoose: (String) -> Unit) {
    var isOpen by remember { mutableStateOf(false) }
    Box {
        TextButton(
            { isOpen = true },
            colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
        ) {
            Icon(Icons.Outlined.LocationOn, null, Modifier.size(20.dp))
            Text(selected, Modifier.padding(start = 4.dp), style = MaterialTheme.typography.labelLarge)
        }
        DropdownMenu(isOpen, { isOpen = false }, shape = MaterialTheme.shapes.medium) {
            // The user's own city first
            (listOf(AllCities, home) + Cities).distinct().forEach { city ->
                DropdownMenuItem({ Text(city) }, { onChoose(city); isOpen = false })
            }
        }
    }
}
