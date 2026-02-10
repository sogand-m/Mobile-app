package com.example.travelapp3.repository

import android.util.Log
import com.example.travelapp3.model.TravelReview
import com.example.travelapp3.model.TravelReviewDTO
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

class TravelReviewsRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val reviews = firestore.collection("travel_reviews")

    suspend fun getByTravelIdAwait(
        travelProposalId: String
    ): List<TravelReview> = suspendCoroutine { cont ->
        getByTravelId(
            travelProposalId,
            onSuccess = { cont.resume(it) },
            onFailure = { cont.resumeWithException(it) }
        )
    }

    suspend fun getByReviewIdAwait(
        reviewId: String,

    ): TravelReview = suspendCoroutine { cont ->
        getByReviewId(
            reviewId,
            onSuccess = { cont.resume(it) },
            onFailure = { cont.resumeWithException(it) }
        )
    }


    private fun getByTravelId(
        id: String,
        onSuccess: (List<TravelReview>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        reviews.whereEqualTo("travelProposalId", id).get()
            .addOnSuccessListener { doc ->
                val reviews = doc.documents.mapNotNull { document ->
                    val dto = document.toObject(TravelReviewDTO::class.java)
                    if (dto != null) {
                        TravelReview(
                            id = document.id,
                            travelProposalId = dto.travelProposalId,
                            creatorId = dto.creatorId,
                            title = dto.title,
                            description = dto.description,
                            rating = dto.rating,
                            imageUris = dto.imageUris,
                            tips = dto.tips
                        )
                    } else {
                        Log.w("TravelReviewsRepository", "Document ${document.id} is not a valid TravelReviewDTO")
                        null
                    }
                }
                onSuccess(reviews)
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun getByReviewId(
        id: String,
        onSuccess: (TravelReview) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        reviews.document(id).get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    onFailure(Exception("No travel review found with ID: $id"))
                } else {
                    val dto = document.toObject(TravelReviewDTO::class.java)
                    if (dto != null) {
                        val travelReview = TravelReview(
                            id = document.id, // ← usa l'ID del documento
                            travelProposalId = dto.travelProposalId,
                            creatorId = dto.creatorId,
                            title = dto.title,
                            description = dto.description,
                            rating = dto.rating,
                            imageUris = dto.imageUris,
                            tips = dto.tips
                        )
                        onSuccess(travelReview)
                    } else {
                        onFailure(Exception("Document is not a valid TravelReviewDTO"))
                    }
                }
            }
            .addOnFailureListener { onFailure(it) }
    }

    fun save(
        travelReview: TravelReview,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val dto = TravelReviewDTO(
            id = travelReview.id,
            travelProposalId = travelReview.travelProposalId,
            creatorId = travelReview.creatorId,
            title = travelReview.title,
            description = travelReview.description,
            rating = travelReview.rating,
            imageUris = travelReview.imageUris,
            tips = travelReview.tips
        )
        reviews.add(dto)
            .addOnSuccessListener { docRef ->
                Log.i("TravelReviewsRepository", "Travel review created with ID: ${docRef.id}")
                onSuccess(docRef.id)
            }
            .addOnFailureListener {
                Log.e("TravelReviewsRepository", "Error creating travel review: ${it.message}", it)
                onFailure(it)
            }
    }

    fun delete(
        travelReviewId: String,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        reviews.document(travelReviewId)
            .delete()
            .addOnSuccessListener {
                Log.i("TravelReviewsRepository", "Travel review deleted with ID: $travelReviewId")
                onSuccess(travelReviewId)
            }
            .addOnFailureListener {
                Log.e("TravelReviewsRepository", "Error deleting travel review: ${it.message}", it)
                onFailure(it)
            }
    }

    fun update(
        travelReview: TravelReview,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val dto = TravelReviewDTO(
            id = travelReview.id,
            travelProposalId = travelReview.travelProposalId,
            creatorId = travelReview.creatorId,
            title = travelReview.title,
            description = travelReview.description,
            rating = travelReview.rating,
            imageUris = travelReview.imageUris,
            tips = travelReview.tips
        )
        reviews.document(travelReview.id)
            .set(dto)
            .addOnSuccessListener {
                Log.i("TravelReviewsRepository", "Travel review updated with ID: ${travelReview.id}")
                onSuccess(travelReview.id)
            }
            .addOnFailureListener {
                Log.e("TravelReviewsRepository", "Error updating travel review: ${it.message}", it)
                onFailure(it)
            }
    }
}