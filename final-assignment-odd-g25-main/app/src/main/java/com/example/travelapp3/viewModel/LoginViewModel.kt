package com.example.travelapp3.viewModel

import android.annotation.SuppressLint
import android.content.Context
import android.credentials.CredentialManager
import android.util.Log
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
//import androidx.credentials.CustomCredential
//import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.ViewModel
import com.example.travelapp3.repository.UserRepository
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
//import com.google.android.libraries.identity.googleid.GetGoogleIdOption
//import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel: ViewModel() {
    val webClientID = "835391026922-97d36ibskv3upupcubl1v2bls5fekhs1.apps.googleusercontent.com";
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn
    private val auth = Firebase.auth;

    fun sendPasswordResetEmail(
        email: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {

        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onSuccess()
                } else {
                    val error = task.exception?.localizedMessage ?: "An error occurred"
                    onError(error)
                }
            }
    }

    fun registerWithEmailPassword(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {


        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {

                    onSuccess()
                } else {
                    val errorMessage = when (val exception = task.exception) {
                        is FirebaseAuthUserCollisionException
                             -> "This email is already registered"
                        is FirebaseAuthWeakPasswordException -> "The password is too weak"
                        is FirebaseAuthInvalidCredentialsException -> "Invalid email format"
                        else -> exception?.localizedMessage ?: "Unknown error occurred"
                    }
                    onError(errorMessage)
                }
            }
    }

    fun loginWithEmailPassword(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {


        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {

                    onSuccess()
                } else {
                    val errorMessage = task.exception?.localizedMessage ?: "Errore sconosciuto"
                    onError(errorMessage)
                }
            }
    }

    /*@SuppressLint("CoroutineCreationDuringComposition")
    fun requestGoogleLogin(context: Context, onSuccess: () -> Unit, onError: (Throwable) -> Unit) {
        val credentialManager = androidx.credentials.CredentialManager.create(context)

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientID).setAutoSelectEnabled(true).build()


        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = credentialManager.getCredential(context, request)
                val credential = result.credential

                if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    // Create Google ID Token
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)

                    // Sign in to Firebase with using the token
                    firebaseAuthWithGoogle(googleIdTokenCredential.idToken, onSuccess, onError)
                } else {
                    Log.w("GOOGLE", "Credential is not of type Google ID!")
                }
            } catch (e: Exception) {
                Log.e("GOOGLE", "Errore durante il login", e)
                onError(e)
            }
        }
    }
*/

    fun firebaseAuthWithGoogle(idToken: String, onSuccess: () -> Unit, onError: (Throwable) -> Unit) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        Firebase.auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("WOOOW", "signInWithCredential:success")
                    val user = Firebase.auth.currentUser
                    onSuccess()
                } else {
                    Log.w("wooow", "signInWithCredential:failure", task.exception)
                    onError(task.exception ?: Exception("Errore sconosciuto"))
                }
            }

    }


}