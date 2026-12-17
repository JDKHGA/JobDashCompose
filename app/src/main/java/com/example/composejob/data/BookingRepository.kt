package com.example.composejob.data

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object BookingRepository {
    private val bookings get() = supabase.from("bookings")

    /** Jobs the user is part of, on either side. Most recently changed first. */
    fun watchMine(): Flow<List<Booking>> =
        watch(Table.BOOKINGS, Table.REVIEWS, Table.PROFILES) {
            supabase.from("booking_list")
                .select { order("updated_at", Order.DESCENDING) }
                .decodeList()
        }

    /** The database fills in the rest from the listing. */
    suspend fun send(listing: Listing, message: String, priceGhs: Long) {
        bookings.insert(
            buildJsonObject {
                put("listing_id", listing.id)
                put("message", message.trim())
                put("price_ghs", priceGhs)
            }
        )
        changed(Table.BOOKINGS)
    }

    suspend fun setStatus(bookingId: String, status: BookingStatus) {
        bookings.update({ set("status", status.name) }) { filter { eq("id", bookingId) } }
        changed(Table.BOOKINGS)
    }

    suspend fun review(bookingId: String, rating: Int, comment: String) {
        supabase.from("reviews").insert(
            buildJsonObject {
                put("booking_id", bookingId)
                put("rating", rating)
                put("comment", comment.trim())
            }
        )
        changed(Table.REVIEWS)
    }

    /** Newest first. */
    fun watchReviewsOf(workerId: String): Flow<List<Review>> = watch(Table.REVIEWS) {
        supabase.from("review_list").select {
            filter { eq("worker_id", workerId) }
            order("created_at", Order.DESCENDING)
        }.decodeList()
    }
}
