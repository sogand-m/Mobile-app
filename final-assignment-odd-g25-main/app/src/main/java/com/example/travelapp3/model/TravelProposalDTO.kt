package com.example.travelapp3.model

data class TravelProposalDTO(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val eventType: List<String> = emptyList(),
    val imagePath: String = "",
    val creatorId: String = "",

    val location: String = "",
    val continent: String = "",
    val startDate: String = "",
    val endDate: String = "",

    val groupSize: Int = 0,
    val itinerary: List<StopoverDTO> = emptyList(),
    val activities: List<ActivityDTO> = emptyList(),

    val price: Double = 0.0,
    val participantsIds: List<String> = emptyList(),
    val rejectedParticipantsIds: List<String> = emptyList(),
    val pendingParticipantsIds: List<String> = emptyList()
)

data class StopoverDTO(
    val location: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val suggestedActivities: List<ActivityDTO> = emptyList(),
    val canExploreFreely: Boolean = true
)

data class ActivityDTO(
    val name: String = "",
    val description: String = ""
)
