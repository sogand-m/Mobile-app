package com.example.travelapp3.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelapp3.model.ChatMessage
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private var chatListener: ListenerRegistration? = null

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    fun sendMessage(chatId: String, message: ChatMessage) {
        firestore.collection("chats")
            .document(chatId)
            .collection("messages")
            .add(message)
    }

    fun startListening(chatId: String) {
        chatListener?.remove()
        chatListener = firestore.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val msgList = snapshot.documents.mapNotNull { it.toObject(ChatMessage::class.java) }
                _messages.value = msgList
            }
    }

    fun stopListening() {
        chatListener?.remove()
        chatListener = null
    }
}
