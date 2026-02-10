package com.example.travelapp3.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.travelapp3.model.UserReview
import com.example.travelapp3.repository.UserReviewsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

class UserReviewViewModel : ViewModel() {
    private val _userReviews = MutableStateFlow<List<UserReview>>(emptyList())
    val userReviews: StateFlow<List<UserReview>> = _userReviews
    val repository = UserReviewsRepository()


    suspend fun load(userId: String) = withContext(Dispatchers.IO) {
        try {
            _userReviews.value = repository.getByUserIdAwait(userId)
            Log.i("UserReviews","User reviews fetched successfully for userId: $userId")
        } catch (e: Exception) {
            Log.e("UserReviews", "Error during user reviews fetch: ${e.message}", e)
            _userReviews.value = emptyList()
        }
    }

    suspend fun delete(reviewId: String) = withContext(Dispatchers.IO) {
        try {
           repository.delete(
               reviewId,
               onSuccess = {
                   _userReviews.value = _userReviews.value.filter { it.id != reviewId }
                   Log.i("UserReviews", "User review deleted successfully for id: $reviewId")
               },
               onFailure = { error ->
                   Log.e("UserReviews", "Error: $error")
               }
            );

        } catch (e: Exception) {
            Log.e("UserReviews", "Error during user reviews fetch: ${e.message}", e)
            _userReviews.value = emptyList()
        }
    }
    suspend fun save(userReview: UserReview, onSuccess: ()-> Unit) = withContext(Dispatchers.IO) {
        try {
            repository.save(
                userReview,
                onSuccess = { onSuccess() },
                onFailure = {error-> Log.e("UserReviews", "Error: $error")}
            )
            Log.i("UserReviews", "User review saved successfully: $userReview")
        } catch (e: Exception) {
            Log.e("UserReviews", "Error during user review save: ${e.message}", e)
        }
    }

    suspend fun update(userReview: UserReview, onSuccess: ()-> Unit) = withContext(Dispatchers.IO) {
        try {
            repository.update(
                userReview,
                onSuccess = { onSuccess() },
                onFailure = {error-> Log.e("UserReviews", "Error: $error")}
            )
            Log.i("UserReviews", "User review updated successfully: $userReview")
        } catch (e: Exception) {
            Log.e("UserReviews", "Error during user review updating: ${e.message}", e)
        }
    }
}