package com.example.travelapp3.ui
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.travelapp3.viewModel.LoginViewModel

@Composable
fun ForgotPasswordScreen(
    viewModel: LoginViewModel,
   navHostController: NavHostController
) {
    val email = remember { mutableStateOf("") }
    val emailError = remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Reset your password",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        OutlinedTextField(
            value = email.value,
            onValueChange = {
                email.value = it
                emailError.value = null
            },
            label = { Text("Email") },
            singleLine = true,
            isError = emailError.value != null,
            modifier = Modifier.fillMaxWidth()
        )

        emailError.value?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.value).matches()) {
                    emailError.value = "Please enter a valid email"
                    return@Button
                }

                viewModel.sendPasswordResetEmail(
                    email = email.value,
                    onSuccess = {
                        navHostController.popBackStack()
                    },
                    onError = { error ->
                        emailError.value = error
                    }
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Send Reset Link")
        }
        Text("You'll receive info on this email, if it exists in our database")
    }
}
