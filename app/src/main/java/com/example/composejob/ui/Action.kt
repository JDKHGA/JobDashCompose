package com.example.composejob.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.composejob.data.userMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Something the user started, such as saving a form. Runs once at a time. */
class Action(private val scope: CoroutineScope) {
    var isRunning by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)

    fun run(onDone: () -> Unit = {}, block: suspend () -> Unit) {
        if (isRunning) return
        isRunning = true
        error = null
        scope.launch {
            try {
                block()
                onDone()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.userMessage()
            } finally {
                isRunning = false
            }
        }
    }
}
