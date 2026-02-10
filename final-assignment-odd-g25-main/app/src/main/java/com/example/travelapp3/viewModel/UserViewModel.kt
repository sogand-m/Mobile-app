package com.example.travelapp3.viewModel

import UserStorage
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.travelapp3.model.User
import com.example.travelapp3.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import android.util.Log
import com.example.travelapp3.repository.UserRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

var loggedUser: User? = null

class UserViewModel: ViewModel() {

    private val _usersMap = MutableStateFlow<Map<String, User>>(emptyMap())
    val usersMap: StateFlow<Map<String, User>> = _usersMap

    suspend fun getUserById(id: String?): User? {
        if (id == null) return null

        _usersMap.value[id]?.let { return it } //returning from cache
        val user = UserRepository.getUserById(id).getOrNull()

        if (user != null) {
            _usersMap.value = _usersMap.value.toMutableMap().apply {
                put(id, user)
            }
        }

        return user
    }

    suspend fun init (context:Context) {
        if (Firebase.auth.currentUser != null){
            loggedUser = getUserById(Firebase.auth.currentUser!!.uid);
        }

    }

    suspend fun updateUser( newUser: User){
        UserRepository.updateUser(newUser);
    }

}

/*class UserViewModelFactory() : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            return UserViewModel()  as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}*/