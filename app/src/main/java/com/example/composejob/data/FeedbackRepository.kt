package com.example.composejob.data

import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object FeedbackRepository {
    /** @param subject what the report is about, e.g. a listing's title and id */
    suspend fun send(subject: String, message: String) {
        supabase.from("feedback").insert(
            buildJsonObject {
                put("subject", subject.take(200))
                put("message", message.trim())
            }
        )
    }
}
