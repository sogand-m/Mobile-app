package com.example.travelapp3.data

import com.example.travelapp3.model.User
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseUserHelper {

    private val db = FirebaseFirestore.getInstance()

    /**
     * Fetches user data from Firestore by userId.
     * @param userId: The ID of the user (e.g. proposal.creatorId)
     * @param onSuccess: Callback with User object
     * @param onFailure: Callback with Exception
     */
    fun getUserById(
        userId: String,
        onSuccess: (User) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("users")
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                val user = document.toObject(User::class.java)
                if (user != null) {
                    onSuccess(user)
                } else {
                    onFailure(Exception("User not found"))
                }
            }
            .addOnFailureListener { onFailure(it) }
    }
}
