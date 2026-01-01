package com.example.composejob.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composejob.models.Message
import com.example.composejob.models.User
import com.example.composejob.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed class ChatUiState {
    object Loading : ChatUiState()
    data class Success(val messages: List<Message>, val otherUser: User?) : ChatUiState()
    data class Error(val message: String) : ChatUiState()
}

class ChatViewModel(
    private val otherUserId: String,
    private val repository: ChatRepository = ChatRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<ChatUiState>(ChatUiState.Loading)
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var chatId: String? = null
    private var otherUser: User? = null

    init {
        initializeChat()
    }

    private fun initializeChat() {
        viewModelScope.launch {
            try {
                otherUser = repository.getUser(otherUserId)
                chatId = repository.createChatIfNotExists(otherUserId)
                listenForMessages(chatId!!)
            } catch (e: Exception) {
                _uiState.value = ChatUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    private fun listenForMessages(chatId: String) {
        viewModelScope.launch {
            repository.getMessages(chatId).collectLatest { messages ->
                _uiState.value = ChatUiState.Success(messages, otherUser)
            }
        }
    }

    fun sendMessage(text: String) {
        val currentChatId = chatId ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            try {
                repository.sendMessage(currentChatId, text)
            } catch (e: Exception) {
                // Handle error (e.g., show a toast or update UI)
            }
        }
    }
}
