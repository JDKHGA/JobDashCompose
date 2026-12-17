package com.example.composejob.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.composejob.data.Listing
import com.example.composejob.data.smallPhotoUrl
import com.example.composejob.ui.categoryIcon
import com.example.composejob.ui.formatAgo
import com.example.composejob.ui.formatCedis
import com.example.composejob.ui.theme.StarYellow
import com.example.composejob.ui.theme.containerColors
import com.example.composejob.ui.theme.textColor
import java.util.Locale

/** @param showOwner false on a page that's all one person's listings */
@Composable
fun ListingRow(
    listing: Listing,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showOwner: Boolean = true
) {
    Row(
        modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = ScreenMargin, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ListingPicture(listing, Modifier.size(108.dp).clip(MaterialTheme.shapes.large))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                listing.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (showOwner) OwnerLine(listing)
            Text(
                formatCedis(listing.priceGhs),
                style = MaterialTheme.typography.titleLarge,
                color = listing.type.textColor()
            )
            Text(
                listOfNotNull(
                    if (listing.open) null else "Closed",
                    listing.city,
                    formatAgo(listing.createdAt.toEpochMilliseconds())
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun OwnerLine(listing: Listing) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            listing.ownerName,
            Modifier.weight(1f, fill = false),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (listing.ownerRating != null) {
            Icon(Icons.Filled.Star, "Rated", Modifier.size(16.dp), StarYellow)
            Text(
                String.format(Locale.UK, "%.1f", listing.ownerRating),
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}

/** The first photo, or the category's tool if there are none. */
@Composable
private fun ListingPicture(listing: Listing, modifier: Modifier) {
    val photo = listing.photos.firstOrNull()
    if (photo != null) {
        Photo(smallPhotoUrl(photo), null, modifier)
        return
    }
    val (container, content) = listing.type.containerColors()
    Box(modifier.background(container), Alignment.Center) {
        Icon(categoryIcon(listing.category), null, Modifier.size(44.dp), tint = content)
    }
}
