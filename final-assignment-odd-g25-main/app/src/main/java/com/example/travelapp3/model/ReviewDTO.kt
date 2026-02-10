package com.example.travelapp3.model

abstract class ReviewDTO(
    val creatorId: String,
    var title: String,
    var description: String,
    var rating: Int
) {
    init {
        require(rating in 0..5) { "Rating must be between 0.0 and 5.0." }
    }
}

class TravelReviewDTO(
    val id: String = "0",
    val travelProposalId: String = "",
    creatorId: String = "",
    title: String = "Travel review title",
    description: String = "Travel review description",
    rating: Int = 5,
    val imageUris: List<String> = emptyList(),
    val tips: List<String> = emptyList(),
) : ReviewDTO(creatorId, title, description, rating)

class UserReviewDTO(
    val id: String = "0",
    val reviewedUserId: String = "",
    creatorId: String = "",
    title: String = "User review title",
    description: String = "User review description",
    rating: Int = 5
) : ReviewDTO(creatorId, title, description, rating)