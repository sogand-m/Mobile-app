package com.example.travelapp3.model

import androidx.navigation.NavDeepLink
import java.time.LocalDateTime

enum class NotificationType {
    LastMinuteProposal,
    NewApplication,
    ReviewReceived,
    ApplicationUpdated,
    RecommendedProposal,
}

data class Notification(
    val id: Int,
    val recipient: User,
    val sender: User?,
    val type: NotificationType,
    val message: String,
    val relatedProposal: TravelProposal?,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    var isRead: Boolean = false,
    val deepLink: String
)