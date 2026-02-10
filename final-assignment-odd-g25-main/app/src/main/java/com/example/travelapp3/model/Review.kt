package com.example.travelapp3.model

abstract class Review(
    var creatorId: String,

    var title: String,
    var description: String,
    var rating: Int
) {
    init {
        require(rating in 0..5) { "Rating must be between 0.0 and 5.0." }
    }
}

class TravelReview(
    val id: String,
    creatorId: String,
    val travelProposalId: String,

    title: String,
    description: String,
    rating: Int,

    val imageUris: List<String> = emptyList(),
    val tips: List<String> = emptyList(),
) : Review(creatorId, title, description, rating)

class UserReview(
    val id: String,
    creatorId: String,
    val reviewedUserId: String,

    title: String,
    description: String,
    rating: Int
) : Review(creatorId, title, description, rating)
