package com.example.travelapp3.viewModel

import androidx.lifecycle.ViewModel
import com.example.travelapp3.model.Chat
import com.example.travelapp3.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ChatListViewModel : ViewModel() {
    private val _userChats = MutableStateFlow<List<Chat>>(emptyList())
    val userChats: StateFlow<List<Chat>> = _userChats

    fun loadUserChats(userId: String) {
        ChatRepository().getChatsForUser(userId) {
            _userChats.value = it
        }
    }
}
