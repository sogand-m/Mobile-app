package com.example.travelapp3.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.travelapp3.model.UserReview
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object UserReviewStorageHelper {
    private const val PREF_NAME = "user_reviews"
    private const val KEY_REVIEWS = "user_reviews_list"

    private val gson = Gson()

    fun saveReviews(context: Context, reviews: List<UserReview>) {
        val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = gson.toJson(reviews)
        prefs.edit { putString(KEY_REVIEWS, json) }
    }

    fun loadReviews(context: Context): MutableList<UserReview> {
        val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_REVIEWS, null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<UserReview>>() {}.type
        return gson.fromJson(json, type)
    }

    fun hasSavedReviews(context: Context): Boolean {
        val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.contains(KEY_REVIEWS)
    }
}
