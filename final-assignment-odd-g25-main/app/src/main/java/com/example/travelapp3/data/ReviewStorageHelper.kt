package com.example.travelapp3.data

import android.content.Context
import android.content.SharedPreferences
import com.example.travelapp3.model.TravelReview
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.core.content.edit

object ReviewStorageHelper {
    private const val PREF_NAME = "travel_reviews"
    private const val KEY_REVIEWS = "reviews"

    private val gson = Gson()

    fun saveReviews(context: Context, reviews: List<TravelReview>) {
        val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = gson.toJson(reviews)
        prefs.edit { putString(KEY_REVIEWS, json) }
    }

    fun loadReviews(context: Context): MutableList<TravelReview> {
        val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_REVIEWS, null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<TravelReview>>() {}.type
        return gson.fromJson(json, type)
    }

    fun hasSavedReviews(context: Context): Boolean {
        val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.contains(KEY_REVIEWS)
    }
}
