package com.example.travelapp3.model

import android.util.Patterns


data class User(
    var id: String = "-",
    var imageURL: String? = null,
    var type: String = "",
    var favoriteDestinations: List<String> = emptyList(),
    var fullName: String = "",
    var nickname: String = "",
    var email: String = "",
    var bio: String = "",
    var wishList: MutableList<String> = mutableListOf()
)


fun isValidFullName(FullName: String): Boolean {
    return FullName.isNotBlank() && FullName.length > 2
}

fun isValidEmail(email: String): Boolean {
    return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
}


fun isValidNickname(nickname: String): Boolean {
    val names = listOf("Jane", "Spider Man", "Simone Giammy", "Super Mario")
    return nickname.isNotBlank() && !names.contains(nickname)
}