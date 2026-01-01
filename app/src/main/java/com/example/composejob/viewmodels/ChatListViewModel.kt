package com.example.composejob.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composejob.models.Chat
import com.example.composejob.models.User
import com.example.composejob.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed class ChatListUiState {
    object Loading : ChatListUiState()
    data class Success(val chats: List<Chat>) : ChatListUiState()
    data class Error(val message: String) : ChatListUiState()
}

class ChatListViewModel(private val repository: ChatRepository = ChatRepository()) : ViewModel() {

    private val _uiState = MutableStateFlow<ChatListUiState>(ChatListUiState.Loading)
    val uiState: StateFlow<ChatListUiState> = _uiState.asStateFlow()

    private val _otherUsers = MutableStateFlow<Map<String, User>>(emptyMap())
    val otherUsers: StateFlow<Map<String, User>> = _otherUsers.asStateFlow()

    init {
        loadChats()
    }

    private fun loadChats() {
        viewModelScope.launch {
            repository.getChats().collectLatest { chats ->
                val chatsWithUsers = chats.map { chat ->
                    val otherUserId = chat.participants.firstOrNull { it != repository.currentUserId }
                    if (otherUserId != null && !_otherUsers.value.containsKey(otherUserId)) {
                        fetchUser(otherUserId)
                    }
                    chat
                }
                _uiState.value = ChatListUiState.Success(chatsWithUsers)
            }
        }
    }

    private fun fetchUser(userId: String) {
        viewModelScope.launch {
            val user = repository.getUser(userId)
            if (user != null) {
                _otherUsers.value = _otherUsers.value + (userId to user)
            }
        }
    }
}
