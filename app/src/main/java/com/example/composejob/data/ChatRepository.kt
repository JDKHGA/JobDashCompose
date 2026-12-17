package com.example.composejob.data

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.time.Clock

object ChatRepository {
    private const val MessageLimit = 200L

    private val messages get() = supabase.from("messages")

    /** Most recent first. */
    fun watchMine(): Flow<List<Chat>> = watch(Table.MESSAGES, Table.PROFILES) {
        supabase.from("chat_list").select { order("created_at", Order.DESCENDING) }.decodeList()
    }

    /** The latest messages, newest first. People can only load their own. */
    fun watchMessages(otherId: String): Flow<List<Message>> = watch(Table.MESSAGES) {
        messages.select {
            filter {
                or {
                    eq("sender_id", otherId)
                    eq("recipient_id", otherId)
                }
            }
            order("created_at", Order.DESCENDING)
            limit(MessageLimit)
        }.decodeList()
    }

    suspend fun send(otherId: String, text: String) {
        messages.insert(
            buildJsonObject {
                put("recipient_id", otherId)
                put("text", text.trim())
            }
        )
        changed(Table.MESSAGES)
    }

    suspend fun markRead(otherId: String) {
        messages.update({ set("read_at", Clock.System.now().toString()) }) {
            filter {
                eq("sender_id", otherId)
                exact("read_at", null)
            }
        }
        changed(Table.MESSAGES)
    }
}
