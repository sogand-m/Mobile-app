package com.example.travelapp3.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.travelapp3.model.TravelReview
import com.example.travelapp3.repository.TravelReviewsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

class TravelReviewViewModel : ViewModel() {
    private val _travelReviews = MutableStateFlow<List<TravelReview>>(emptyList())
    val travelReviews: StateFlow<List<TravelReview>> = _travelReviews
    val repository = TravelReviewsRepository()

    suspend fun load(travelProposalId: String) = withContext(Dispatchers.IO) {
        try {
            _travelReviews.value = repository.getByTravelIdAwait(travelProposalId)
            Log.i("TravelReviews", "Travel reviews fetched successfully for travelProposalId: $travelProposalId")
        } catch (e: Exception) {
            _travelReviews.value = emptyList()
            Log.e("TravelReviews", "Error during travel reviews fetch: ${e.message}", e)
        }
    }

    suspend fun save(travelReview: TravelReview, onSuccess: () -> Unit) = withContext(Dispatchers.IO) {
        try {
            repository.save(
                travelReview,
                onSuccess = { reviewId ->
                    Log.i("TravelReviews", "Travel review saved successfully: $travelReview")
                    onSuccess()
                },
                onFailure = { error ->
                    Log.e("TravelReviews", "Failed to save travel review: $travelReview - Error: $error")
                }
            )
        } catch (e: Exception) {
            Log.e("TravelReviews", "Error during travel review save: ${e.message}", e)
        }
    }

    suspend fun update(travelReview: TravelReview, onSuccess: () -> Unit) = withContext(Dispatchers.IO) {
        try {
            repository.update(
                travelReview,
                onSuccess = {
                    Log.i("TravelReviews", "Travel review updated successfully: $travelReview")
                    onSuccess()
                },
                onFailure = { error ->
                    Log.e("TravelReviews", "Travel review update failed: $travelReview -  Error: $error")
                }
            )
        } catch (e: Exception) {
            Log.e("TravelReviews", "Error during travel review update: ${e.message}", e)
        }
    }

    suspend fun delete(reviewId: String) = withContext(Dispatchers.IO) {
        try {
            repository.delete(
                reviewId,
                onSuccess = {
                    _travelReviews.value = _travelReviews.value.filter { it.id != reviewId }
                    Log.i("TravelReviews", "Travel review deleted successfully for id: $reviewId")
                },
                onFailure = { error ->
                    Log.e("TravelReviews", "Error: $error")
                }
            )
        } catch (e: Exception) {
            Log.e("TravelReviews", "Error during travel reviews fetch: ${e.message}", e)
            _travelReviews.value = emptyList()
        }
    }
}