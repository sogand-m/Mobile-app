package com.example.travelapp3.ui

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import android.app.Activity
import com.example.travelapp3.repository.UserRepository

import com.example.travelapp3.viewModel.LoginViewModel
import com.example.travelapp3.viewModel.loggedUser
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Composable
fun LoginForm(
    email: String,
    onGoogleClick: ()-> Unit,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    showPassword: Boolean,
    onShowPasswordChange: (Boolean) -> Unit,
    emailError: String?,
    passwordError: String?,
    navController: NavHostController,
    viewModel: LoginViewModel
) {
    Column(
        modifier = Modifier
            .padding(start = 24.dp, end = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Welcome Back",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF00241B),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(15.dp))

        // Email
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Email",
                color = Color(0xFF00241B),
                fontSize = 17.sp) },
            isError = emailError != null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF00241B),
                unfocusedBorderColor = Color(0xFF00241B),
                cursorColor = Color(0xFF00241B)
            ),
            shape = RoundedCornerShape(20.dp)
        )
        if (emailError != null) {
            Text(
                text = emailError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        // Password
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Password",
                color = Color(0xFF00241B),
                fontSize = 17.sp) },
            singleLine = true,
            isError = passwordError != null,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val icon = if (showPassword) Icons.Filled.Visibility else Icons.Default.VisibilityOff
                IconButton(onClick = { onShowPasswordChange(!showPassword) }) {
                    Icon(imageVector = icon, contentDescription = "Toggle Password Visibility")
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF00241B),
                unfocusedBorderColor = Color(0xFF00241B),
                cursorColor = Color(0xFF00241B)
            ),
            shape = RoundedCornerShape(20.dp)
        )
        if (passwordError != null) {
            Text(
                text = passwordError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        TextButton (
            onClick = {
                navController.navigate("forgot-password")
            }
        ) {
            Text("Forget password?",
                color = Color(0xFF00241B),
                style = MaterialTheme.typography.bodyMedium.copy(
                    textDecoration = TextDecoration.Underline
                ))
        }

        // Button Login
        Button(
            onClick = onLoginClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFB46A0F)
            )
        ) {
            Text("Login",
                color = Color(0xFF134B2E),
                fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(15.dp))

        GoogleSignInButton(viewModel = viewModel, navController = navController, onRegisterClick = onGoogleClick)

        Spacer(modifier = Modifier.height(15.dp))

        Row (
            modifier = Modifier
            .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ){
            Text(
                text = "Don't have an account?",
                color = Color(0xFF134B2E),
                style = MaterialTheme.typography.titleMedium
            )

            TextButton(
                onClick = onRegisterClick
            ) {
                Text(
                    "Sign Up",
                    color = Color(0xFF134B2E),
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = TextDecoration.Underline
                    )
                )
            }
        }
    }
}


@Composable
fun GoogleSignInButton(viewModel: LoginViewModel, navController: NavHostController, onRegisterClick: ()->Unit) {
    val context = LocalContext.current
    val activity = context as Activity

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken
            if (idToken != null) {
                viewModel.firebaseAuthWithGoogle(
                    idToken,
                    onSuccess = {
                        Log.d("LOGIN", "Firebase login successful")
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                val user = UserRepository.getUserById(Firebase.auth.currentUser!!.uid)
                                withContext(Dispatchers.Main) {
                                    loggedUser = user.getOrNull();
                                    if (loggedUser == null){
                                        //User needs to create an account
                                        onRegisterClick();
                                    }
                                    else{

                                    navController.navigate("home/0") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                    }
                                }
                            } catch (e: Exception) {
                                Log.e("LOGIN", "Errore durante il recupero utente", e)
                            }
                        }
                    },
                    onError = { error ->
                        Log.e("LOGIN", "Firebase login failed", error)
                    }
                )

            } else {
                Log.e("LOGIN", "ID token is null")
            }
        } catch (e: ApiException) {
            Log.e("LOGIN", "Google sign-in failed", e)
        }
    }
    TextButton(
        modifier = Modifier
            .fillMaxWidth(),
        onClick = {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(viewModel.webClientID)
                .requestEmail()
                .build()

            val signInClient = GoogleSignIn.getClient(context, gso)
            launcher.launch(signInClient.signInIntent)
        }
    ) {
        Text(
            "Login with Google",
            color = Color(0xFF134B2E),
            style = MaterialTheme.typography.bodyLarge.copy(
                textDecoration = TextDecoration.Underline,
                fontWeight = FontWeight.Bold
            )
        )
    }
}


