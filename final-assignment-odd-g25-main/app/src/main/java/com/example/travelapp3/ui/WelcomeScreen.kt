package com.example.travelapp3.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.travelapp3.R
import com.example.travelapp3.repository.UserRepository
import com.example.travelapp3.viewModel.LoginViewModel
import com.example.travelapp3.viewModel.loggedUser
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun WelcomeScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Background image
        Image(
            painter = painterResource(id = R.drawable.main),
            contentDescription = "Background Image",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 30.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.Start
        ) {
            // Welcome text section
            WelcomeText(
                modifier = Modifier.padding(start = 16.dp, bottom = 32.dp)
            )

            Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ActionButton(
                    text = "Login",
                    onClick = { navController.navigate("login") },
                    modifier = Modifier.weight(1f)
                )

                ActionButton(
                    text = "Sign Up",
                    onClick = { navController.navigate("register") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun WelcomeText(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = "Life is all",
            fontSize = 50.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            lineHeight = 55.sp
        )
        Text(
            text = "about journey.",
            fontSize = 50.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            lineHeight = 55.sp
        )
        Text(
            text = "Find yours.",
            fontSize = 50.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            lineHeight = 55.sp
        )
    }
}

@Composable
private fun ActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFB46A0F),
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Background image
        Image(
            painter = painterResource(id = R.drawable.main),
            contentDescription = "Background Image",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Card(
            modifier = Modifier.width(350.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            LoginForm(
                email = email,
                onEmailChange = {
                    email = it
                    emailError = null // Clear error when user types
                },
                password = password,
                onPasswordChange = {
                    password = it
                    passwordError = null // Clear error when user types
                },
                onGoogleClick = {
                    // TODO: Handle Google login
                },
                onRegisterClick = { navController.navigate("register") },
                onLoginClick = {
                    if (validateLoginInput(email, password) { emailErr, passErr ->
                            emailError = emailErr
                            passwordError = passErr
                        }) {
                        isLoading = true
                        viewModel.loginWithEmailPassword(
                            email = email,
                            password = password,
                            onError = { error ->
                                isLoading = false
                                passwordError = error
                            },
                            onSuccess = {
                                coroutineScope.launch {
                                    try {
                                        val user = withContext(Dispatchers.IO) {
                                            UserRepository.getUserById(Firebase.auth.currentUser!!.uid).getOrNull()
                                        }

                                        if (user != null) {
                                            loggedUser = user
                                            navController.navigate("home/0") {
                                                popUpTo("welcome") { inclusive = true }
                                            }
                                        } else {
                                            passwordError = "Could not retrieve user data"
                                        }
                                    } catch (e: Exception) {
                                        passwordError = "Login failed: ${e.message}"
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        )
                    }
                },
                showPassword = showPassword,
                onShowPasswordChange = { showPassword = it },
                emailError = emailError,
                passwordError = passwordError,
                navController = navController,
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun RegisterScreen(
    viewModel: LoginViewModel,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Background image
        Image(
            painter = painterResource(id = R.drawable.main),
            contentDescription = "Background Image",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Card(
            modifier = Modifier.width(350.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            RegisterForm(
                viewModel = viewModel,
                registeringWithGoogle = false,
                navController = navController
            )
        }
    }
}

/**
 * Validates login input and sets appropriate error messages
 * Returns true if validation passes, false otherwise
 */
private fun validateLoginInput(
    email: String,
    password: String,
    onError: (String?, String?) -> Unit
): Boolean {
    var isValid = true
    var emailError: String? = null
    var passwordError: String? = null

    // Validate email
    if (email.isBlank()) {
        emailError = "Email is required"
        isValid = false
    } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
        emailError = "Please enter a valid email address"
        isValid = false
    }

    // Validate password
    if (password.isBlank()) {
        passwordError = "Password is required"
        isValid = false
    } else if (password.length < 6) {
        passwordError = "Password must be at least 6 characters"
        isValid = false
    }

    onError(emailError, passwordError)
    return isValid
}