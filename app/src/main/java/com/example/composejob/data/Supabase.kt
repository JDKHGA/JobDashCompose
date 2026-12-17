package com.example.composejob.data

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.FlowType
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import io.github.jan.supabase.serializer.KotlinXSerializer
import io.github.jan.supabase.storage.Storage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.seconds

// This key is meant to be public. What a person may see and do is decided by the database's own
// rules, in supabase/migrations.
private const val Url = "https://wynaxlqhkzderawtmmaf.supabase.co"
private const val PublishableKey = "sb_publishable_zHP3MYgdtKv4E_SSRUtVZw_bZZC1KTp"

internal val supabase = createSupabaseClient(Url, PublishableKey) {
    defaultSerializer = KotlinXSerializer(Json { ignoreUnknownKeys = true })
    requestTimeout = 20.seconds
    install(Auth) { flowType = FlowType.PKCE }
    install(Postgrest)
    install(Storage)
    install(Realtime) { maxAttempts = Int.MAX_VALUE }
}

/** Kept while the login can't be refreshed, such as after a long time offline. */
internal val userId = MutableStateFlow<String?>(null)

/** The logged-in user's id. Only call this from screens that need a login. */
internal val myId: String get() = checkNotNull(userId.value) { "Not logged in" }

internal enum class Table { PROFILES, LISTINGS, BOOKINGS, REVIEWS, MESSAGES }

private val localChanges = MutableSharedFlow<Table>(extraBufferCapacity = 64)

/** Call after saving something, so that the screens showing it load it again. */
internal fun changed(vararg tables: Table) = tables.forEach(localChanges::tryEmit)

/** Other people's messages and changes to jobs, as they happen. */
@OptIn(ExperimentalCoroutinesApi::class)
private val remoteChanges = userId
    .flatMapLatest { if (it == null) emptyFlow() else listenForChanges() }
    .shareIn(
        CoroutineScope(SupervisorJob() + Dispatchers.Default),
        SharingStarted.WhileSubscribed(5_000)
    )

private fun listenForChanges(): Flow<Table> = channelFlow {
    val channel = supabase.channel("changes")
    val tables = mapOf("messages" to Table.MESSAGES, "bookings" to Table.BOOKINGS)
    tables.forEach { (name, table) ->
        channel.postgresChangeFlow<PostgresAction>("public") { this.table = name }
            .onEach { send(table) }
            .launchIn(this)
    }
    // Catch up with anything missed while disconnected
    channel.status
        .filter { it == RealtimeChannel.Status.SUBSCRIBED }
        .onEach { tables.values.forEach { table -> send(table) } }
        .launchIn(this)
    try {
        channel.subscribe()
        awaitCancellation()
    } finally {
        withContext(NonCancellable) { supabase.realtime.removeChannel(channel) }
    }
}.retryWhen { _, _ -> delay(5.seconds); true }

/** What [fetch] returns, now and whenever one of the [tables] changes. */
internal fun <T> watch(vararg tables: Table, fetch: suspend () -> T): Flow<T> {
    var isLoaded = false
    return merge(localChanges, remoteChanges)
        .filter { it in tables }
        .onStart { emit(tables.first()) }
        .conflate()
        .transform {
            try {
                emit(fetch())
                isLoaded = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Once something is showing, keep it rather than replace it with an error
                if (!isLoaded) throw e
            }
        }
        .distinctUntilChanged()
}
