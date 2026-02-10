package com.example.travelapp3.repository

import android.util.Log
import com.example.travelapp3.model.TravelProposal
import com.example.travelapp3.model.UserReview
import com.example.travelapp3.model.UserReviewDTO
import com.example.travelapp3.repository.TravelProposalRepository.fetchAllProposals
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

class UserReviewsRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val reviews = firestore.collection("user_reviews")

    suspend fun getByUserIdAwait(userId: String): List<UserReview> = suspendCoroutine { cont ->
        getByUserId(
            userId,
            onSuccess = { cont.resume(it) },
            onFailure = { cont.resumeWithException(it) }
        )
    }

    fun getByUserId(
        userId: String,
        onSuccess: (List<UserReview>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        reviews.whereEqualTo("reviewedUserId", userId)
            .get()
            .addOnSuccessListener { result ->
                val reviews = result.documents.mapNotNull { doc ->
                    val dto = doc.toObject(UserReviewDTO::class.java)
                    if(dto != null) {
                        //TODO replace with Mapper?
                        UserReview(
                            id = doc.id,
                            reviewedUserId = dto.reviewedUserId,
                            title = dto.title,
                            creatorId = dto.creatorId,
                            description = dto.description,
                            rating = dto.rating
                        )
                    } else {
                        Log.w("UserReviewsRepository", "Document ${doc.id} is not a valid UserReviewDTO")
                        null
                    }
                }
                onSuccess(reviews)
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun save(
        userReview: UserReview,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        reviews.add(userReview)
            .addOnSuccessListener { documentReference ->
                Log.i("UserReviewsRepository", "User review created with ID: ${documentReference.id}")
                onSuccess(documentReference.id)
            }
            .addOnFailureListener { exception ->
                Log.e("UserReviewsRepository", "Error creating user review: ${exception.message}", exception)
                onFailure(exception)
            }
    }

    fun delete(
        userReviewId: String,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        reviews.document(userReviewId)
            .delete()
            .addOnSuccessListener {
                Log.i("UserReviewsRepository", "User review deleted with ID: $userReviewId")
                onSuccess(userReviewId)
            }
            .addOnFailureListener { exception ->
                Log.e("UserReviewsRepository", "Error deleting user review: ${exception.message}", exception)
                onFailure(exception)
            }
    }
    fun getById(
        reviewId: String,
        onSuccess: (UserReview) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        reviews.document(reviewId)
            .get()
            .addOnSuccessListener { doc ->
                val dto = doc.toObject(UserReviewDTO::class.java)
                if (dto != null) {
                    val review = UserReview(
                        id = doc.id,
                        reviewedUserId = dto.reviewedUserId,
                        title = dto.title,
                        creatorId = dto.creatorId,
                        description = dto.description,
                        rating = dto.rating
                    )
                    onSuccess(review)
                } else {
                    onFailure(IllegalArgumentException("Documento non valido"))
                }
            }
            .addOnFailureListener { exception ->
                onFailure(exception)
            }
    }

    fun update(
        userReview: UserReview,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val data = mapOf(
            "reviewedUserId" to userReview.reviewedUserId,
            "creatorId" to userReview.creatorId,
            "title" to userReview.title,
            "description" to userReview.description,
            "rating" to userReview.rating
        )

        reviews.document(userReview.id)
            .set(data)
            .addOnSuccessListener {
                Log.i("UserReviewsRepository", "User review updated with ID: ${userReview.id}")
                onSuccess()
            }
            .addOnFailureListener { exception ->
                Log.e("UserReviewsRepository", "Error updating review: ${exception.message}", exception)
                onFailure(exception)
            }
    }

}