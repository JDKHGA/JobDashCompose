package com.example.composejob.data

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** What the user fills in. */
data class ListingDraft(
    val type: ListingType,
    val title: String,
    val category: String,
    val description: String,
    val priceGhs: Long,
    val duration: String,
    val city: String,
    val photos: List<Picture>,
    val open: Boolean,
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
private data class ListingFields(
    /** Only for a new listing, since it can't change */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val type: ListingType? = null,
    val title: String,
    val category: String,
    val description: String,
    @SerialName("price_ghs") val priceGhs: Long,
    val duration: String,
    val city: String,
    val photos: List<String>,
    val open: Boolean,
)

object ListingRepository {
    const val MaxPhotos = 5

    // Browse loads this many of the newest listings and filters them on the phone
    private const val BrowseLimit = 200L

    private val listings get() = supabase.from("listings")
    private val details get() = supabase.from("listing_list")

    /** Newest first. */
    fun watchOpen(): Flow<List<Listing>> = watch(Table.LISTINGS, Table.PROFILES, Table.REVIEWS) {
        details.select {
            filter { eq("open", true) }
            order("created_at", Order.DESCENDING)
            limit(BrowseLimit)
        }.decodeList()
    }

    /** Newest first. */
    fun watchByOwner(ownerId: String): Flow<List<Listing>> = watch(Table.LISTINGS) {
        details.select {
            filter { eq("owner_id", ownerId) }
            order("created_at", Order.DESCENDING)
        }.decodeList()
    }

    /** Null if the listing was deleted. */
    fun watch(id: String): Flow<Listing?> = watch(Table.LISTINGS) { get(id) }

    suspend fun get(id: String): Listing? =
        details.select { filter { eq("id", id) } }.decodeSingleOrNull()

    /** @param old the listing being edited, or null for a new one */
    suspend fun save(draft: ListingDraft, old: Listing?) {
        val added = mutableListOf<String>()
        try {
            val paths = draft.photos.map { photo ->
                when (photo) {
                    is Picture.Stored -> photo.path
                    is Picture.Picked -> storePhoto(photo, withSmall = true).also(added::add)
                }
            }
            val fields = ListingFields(
                type = draft.type.takeIf { old == null },
                title = draft.title.trim(),
                category = draft.category,
                description = draft.description.trim(),
                priceGhs = draft.priceGhs,
                duration = draft.duration,
                city = draft.city,
                photos = paths,
                open = draft.open
            )
            if (old == null) listings.insert(fields)
            else listings.update(fields) { filter { eq("id", old.id) } }
            changed(Table.LISTINGS)
            if (old != null) runCatching { deletePhotos(old.photos - paths.toSet()) }
        } catch (e: Exception) {
            runCatching { deletePhotos(added) }
            throw e
        }
    }

    suspend fun setOpen(id: String, open: Boolean) {
        listings.update({ set("open", open) }) { filter { eq("id", id) } }
        changed(Table.LISTINGS)
    }

    suspend fun delete(listing: Listing) {
        listings.delete { filter { eq("id", listing.id) } }
        changed(Table.LISTINGS, Table.BOOKINGS)
        runCatching { deletePhotos(listing.photos) }
    }
}
