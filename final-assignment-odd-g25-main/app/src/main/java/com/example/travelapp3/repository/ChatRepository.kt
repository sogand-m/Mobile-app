package com.example.travelapp3.repository

import com.example.travelapp3.model.Chat
import com.example.travelapp3.model.ChatMessage
import com.google.firebase.firestore.FirebaseFirestore

class ChatRepository {
    private val db = FirebaseFirestore.getInstance()

    fun createChat(chat: Chat, onSuccess: () -> Unit = {}, onFailure: (Exception) -> Unit = {}) {
        db.collection("chats")
            .document(chat.id)
            .set(chat)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun sendMessage(chatId: String, message: ChatMessage) {
        db.collection("chats")
            .document(chatId)
            .collection("messages")
            .add(message)
    }
    fun getChatsForUser(userId: String, onResult: (List<Chat>) -> Unit) {
        FirebaseFirestore.getInstance()
            .collection("chats")
            .whereArrayContains("participants", userId)
            .get()
            .addOnSuccessListener { snapshot ->
                val chats = snapshot.documents.mapNotNull { it.toObject(Chat::class.java) }
                onResult(chats)
            }
    }

}
