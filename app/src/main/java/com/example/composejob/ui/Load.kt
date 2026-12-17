package com.example.composejob.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import kotlin.time.Duration.Companion.seconds

sealed interface Load<out T> {
    data object Loading : Load<Nothing>
    data class Ready<T>(val value: T) : Load<T>
    data class Failed(val error: Throwable) : Load<Nothing>
}

fun <T> Load<T>.valueOrNull(): T? = (this as? Load.Ready)?.value

/**
 * Live data for a screen. Coming back to a screen shows what was there while it's loaded again.
 * If loading fails with nothing to show, it stays stopped until [retry].
 */
class Live<T>(viewModel: ViewModel, source: () -> Flow<T>) {
    private val attempt = MutableStateFlow(0)
    private var latest: Load<T> = Load.Loading

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<Load<T>> = attempt
        .flatMapLatest {
            source()
                .map<T, Load<T>> { Load.Ready(it) }
                .retryWhen { _, _ -> (latest is Load.Ready).also { if (it) delay(5.seconds) } }
                .onStart { if (latest !is Load.Ready) emit(Load.Loading) }
                .catch { emit(Load.Failed(it)) }
        }
        .onEach { latest = it }
        .stateIn(viewModel.viewModelScope, SharingStarted.WhileSubscribed(5_000), Load.Loading)

    fun retry() {
        attempt.value++
    }
}
