package com.example.travelapp3.model

import java.time.LocalDate

enum class TravelProposalType {
    Relax, Explore, Adventure
}

enum class Continent{
    Asia, Africa, America, Antarctica, Europe, Australia
}

data class Activity(
    val name: String,
    val description: String
)

data class Stopover(
    val location: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val suggestedActivities: Set<Activity>,
    val canExploreFreely: Boolean
)

data class TravelProposal(
    val id: String,
    val title: String,
    val description: String,
    val eventType: List<TravelProposalType>,
    //val imageResId: Int?,
    //val imageUri: String?,
    val imagePath: String,
    //
    val creatorId: String,
    val location: String,
    val continent: Continent,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val groupSize: Int,
    //
    val itinerary: List<Stopover> = emptyList(),
    val activities: List<Activity> = emptyList(),
    //
    val price: Double = 0.0,
    var participants: MutableSet<String>,
    var rejectedParticipants: MutableSet<String>,
    var pendingParticipants: MutableSet<String>,



){
    init {
        require(startDate <= endDate) { "Start date must be before or equal to end date." }
        require(price >= 0) { "Price cannot be negative." }
    }

}