package com.example.composejob.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class Profile(
    val id: String,
    @SerialName("first_name") val firstName: String,
    @SerialName("last_name") val lastName: String,
    val city: String,
    val bio: String,
    /** Where the photo is stored. See [photoUrl]. */
    val photo: String?,
) {
    val name: String get() = "$firstName $lastName"
}

enum class ListingType {
    /** Someone offering their work */
    OFFER,

    /** Someone who needs a job done */
    REQUEST
}

@Serializable
data class Listing(
    val id: String,
    @SerialName("owner_id") val ownerId: String,
    val type: ListingType,
    val title: String,
    val category: String,
    val description: String,
    @SerialName("price_ghs") val priceGhs: Long,
    val duration: String,
    val city: String,
    val photos: List<String>,
    val open: Boolean,
    @SerialName("created_at") val createdAt: Instant,
    @SerialName("owner_name") val ownerName: String,
    @SerialName("owner_photo") val ownerPhoto: String?,
    /** Null if nobody has reviewed them */
    @SerialName("owner_rating") val ownerRating: Double?,
    @SerialName("owner_reviews") val ownerReviews: Int,
)

enum class BookingStatus { PENDING, ACCEPTED, DECLINED, CANCELLED, COMPLETED }

/**
 * An answer to a listing: a client asking for an offered service, or a worker applying for a
 * requested job. The listing's owner accepts or declines it.
 */
@Serializable
data class Booking(
    val id: String,
    /** Null once the listing is deleted */
    @SerialName("listing_id") val listingId: String?,
    @SerialName("listing_title") val listingTitle: String,
    @SerialName("listing_type") val listingType: ListingType,
    @SerialName("owner_id") val ownerId: String,
    @SerialName("applicant_id") val applicantId: String,
    @SerialName("worker_id") val workerId: String,
    @SerialName("client_id") val clientId: String,
    val message: String,
    @SerialName("price_ghs") val priceGhs: Long,
    val status: BookingStatus,
    /** Null if the other person deleted their account */
    @SerialName("other_name") val otherName: String?,
    @SerialName("other_photo") val otherPhoto: String?,
    val reviewed: Boolean,
) {
    fun otherId(me: String) = if (ownerId == me) applicantId else ownerId
}

@Serializable
data class Review(
    @SerialName("booking_id") val bookingId: String,
    @SerialName("listing_title") val listingTitle: String,
    val rating: Int,
    val comment: String,
    @SerialName("created_at") val createdAt: Instant,
    @SerialName("client_name") val clientName: String?,
)

/** The latest message with someone. */
@Serializable
data class Chat(
    @SerialName("other_id") val otherId: String,
    val text: String,
    @SerialName("sender_id") val senderId: String,
    @SerialName("created_at") val createdAt: Instant,
    val unread: Int,
    @SerialName("other_name") val otherName: String?,
    @SerialName("other_photo") val otherPhoto: String?,
)

@Serializable
data class Message(
    val id: String,
    @SerialName("sender_id") val senderId: String,
    val text: String,
    @SerialName("created_at") val createdAt: Instant,
)

const val DeletedAccount = "Deleted account"

val Cities = listOf(
    "Accra", "Bolgatanga", "Cape Coast", "Ho", "Koforidua", "Kumasi", "Sunyani",
    "Takoradi", "Tamale", "Techiman", "Tema", "Wa"
)

val Durations = listOf("A few hours", "One day", "Two to three days", "About a week", "Longer")
