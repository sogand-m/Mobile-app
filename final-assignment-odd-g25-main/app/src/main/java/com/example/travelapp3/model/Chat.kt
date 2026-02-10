package com.example.travelapp3.model

data class Chat(
    val id: String = "",
    val name: String = "",
    val participants: List<String> = emptyList()
)
