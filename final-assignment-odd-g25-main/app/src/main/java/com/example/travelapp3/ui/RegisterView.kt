package com.example.travelapp3.ui

import FirebaseStorageHelper
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.travelapp3.model.User
import com.example.travelapp3.repository.UserRepository
import com.example.travelapp3.viewModel.LoginViewModel
import com.example.travelapp3.viewModel.loggedUser
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterForm(
    navController: NavHostController,
    viewModel: LoginViewModel,
    registeringWithGoogle: Boolean
    ) {
    var step by rememberSaveable { mutableStateOf(1) }

    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var nickname by rememberSaveable { mutableStateOf("") }
    var bio by rememberSaveable { mutableStateOf("") }
    var birthDay by rememberSaveable { mutableStateOf(1) }
    var birthMonth by rememberSaveable { mutableStateOf(0) }
    var birthYear by rememberSaveable { mutableStateOf(2000) }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var nicknameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    var typeTraveler by rememberSaveable { mutableStateOf<String?>(null) }
    val typeTravelerOptions =
        listOf("Adventure", "Relaxation Seeker", "Culture Lover")
    var favoriteDestinations by rememberSaveable { mutableStateOf(listOf<String>()) }
    val destinationOptions = listOf(
        "Beach", "Forest", "Mountain", "City",
        "Desert", "Island", "Countryside", "Lake", "Snow"
    )

    val mutableProfile = remember { mutableStateOf(User()) }
    val showCamera = remember { mutableStateOf(false) }
    val showMenu = remember { mutableStateOf(false) }
    val pickMedia =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                FirebaseStorageHelper.uploadProfilePicture(
                    imageUri = uri,
                    userId = FirebaseAuth.getInstance().currentUser?.uid ?: "anonymous",
                    onSuccess = { downloadUrl ->
                        mutableProfile.value =
                            mutableProfile.value.copy(imageURL = downloadUrl)
                        showCamera.value = false
                    },
                    onFailure = { error ->
                        Log.e("UPLOAD", "Upload failed", error)
                    }
                )
                showMenu.value = false
            } else {
                Log.d("PhotoPicker", "No media selected")
            }
        }


    Column(
        modifier = Modifier
            .padding(start = 24.dp, end = 24.dp)
            .animateContentSize()
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        when (step) {
            1 -> {
                // Step 1: Name + Email
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(top = 12.dp)
                ) {
                    Text(
                        text = "Tell Me About Yourself",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF00241B),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Name
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            mutableProfile.value = mutableProfile.value.copy(fullName = name)
                        },
                        label = {
                            Text("Full Name", color = Color(0xFF00241B), fontSize = 17.sp)
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00241B),
                            unfocusedBorderColor = Color(0xFF00241B),
                            cursorColor = Color(0xFF00241B)
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Email
                    if (!registeringWithGoogle) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                mutableProfile.value = mutableProfile.value.copy(email = email)
                                emailError = null
                            },
                            label = {
                                Text("Email", color = Color(0xFF00241B), fontSize = 17.sp)
                            },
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
                    }
                    if (emailError != null) {
                        Text(
                            text = emailError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Previous Button
                    Button(
                        //onClick = onBack,
                        onClick = {
                            if(step == 1){
                                navController.popBackStack()
                            } else {
                                step = step--
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text(
                            "Previous",
                            color = Color(0xFF134B2E),
                            fontSize = 20.sp
                        )
                    }
                    // "Next" button
                    Button(
                        onClick = {
                            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email)
                                    .matches() && !registeringWithGoogle
                            ) {
                                emailError = "Please enter a valid email"
                                return@Button
                            }
                            step = 2
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(bottom = 30.dp)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text(
                            "Next",
                            color = Color(0xFF134B2E),
                            fontSize = 20.sp
                        )
                    }
                }
            }


            2 -> {
                // Step 2: Nickname

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    Text(
                        text = "What Should I Call You?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF00241B),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Nickname Text Field with Validation
                    OutlinedTextField(
                        value = nickname,
                        onValueChange = {
                            nickname = it
                            mutableProfile.value = mutableProfile.value.copy(nickname = nickname)
                            nicknameError = null  // Clear the error message when user types
                        },
                        label = {
                            Text(
                                "Nickname",
                                color = Color(0xFF00241B),
                                fontSize = 17.sp
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00241B),
                            unfocusedBorderColor = Color(0xFF00241B),
                            cursorColor = Color(0xFF00241B)
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )

                    // Show error if nickname is empty
                    if (nicknameError != null) {
                        Text(
                            text = nicknameError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Previous Button
                    Button(
                        onClick = { step = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text(
                            "Previous",
                            color = Color(0xFF134B2E),
                            fontSize = 20.sp
                        )
                    }

                    // Next Button
                    Button(
                        onClick = {
                            if (nickname.isBlank()) {
                                nicknameError = "Nickname cannot be empty"
                            } else {
                                nicknameError = null
                                step = 3
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text(
                            "Next",
                            color = Color(0xFF134B2E),
                            fontSize = 20.sp
                        )
                    }
                }
            }

            3 -> {
                // Step 3: Avatar

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    Text(
                        text = "Customise Your Profile",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF00241B),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 50.dp)
                    ) {
                        ProfilePhoto(profile = mutableProfile.value, size = 100)

                        TextButton(onClick = {
                            coroutineScope.launch { sheetState.show() }
                        }) {
                            Text(
                                text = "Add photo",
                                color = Color(0xFF00241B)
                            )
                        }

                        AvatarBottomSheet(
                            sheetState = sheetState,
                            coroutineScope = coroutineScope,
                            pickMedia = pickMedia,
                            showCamera = showCamera,
                            onAvatarSelected = {
                                mutableProfile.value =
                                    mutableProfile.value.copy(imageURL = it)
                            }
                        )
                    }

                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Previous Button
                    Button(
                        onClick = { step = 2 },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text(
                            "Previous",
                            color = Color(0xFF134B2E),
                            fontSize = 20.sp
                        )
                    }

                    // Next Button
                    Button(
                        onClick = { step = 4 },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text(
                            "Next",
                            color = Color(0xFF134B2E),
                            fontSize = 20.sp
                        )
                    }
                }
            }

            4 -> {
                // Step 4: Bio

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    Text(
                        text = "Tell Me About Yourself",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF00241B),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = bio,
                        onValueChange = {
                            bio = it
                            mutableProfile.value = mutableProfile.value.copy(bio = bio)
                        },
                        label = {
                            Text(
                                "Biography",
                                color = Color(0xFF00241B),
                                fontSize = 17.sp
                            )
                        },
                        singleLine = false,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .fillMaxWidth()
                            .height(250.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00241B),
                            unfocusedBorderColor = Color(0xFF00241B),
                            cursorColor = Color(0xFF00241B)
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { step = 3 },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text("Previous", color = Color(0xFF134B2E), fontSize = 20.sp)
                    }

                    Button(
                        onClick = { step = 5 },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text("Next", color = Color(0xFF134B2E), fontSize = 20.sp)
                    }
                }
            }

            5 -> {
                // Step 5: birthday

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    Text(
                        text = "What Is Your Birthday?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF00241B),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    DateOfBirthPicker(
                        selectedDay = birthDay,
                        selectedMonth = birthMonth,
                        selectedYear = birthYear,
                        onDaySelected = { birthDay = it },
                        onMonthSelected = { birthMonth = it },
                        onYearSelected = { birthYear = it }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { step = 4 },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text("Previous", color = Color(0xFF134B2E), fontSize = 20.sp)
                    }

                    Button(
                        onClick = {
                            if (registeringWithGoogle) {
                                step = 7
                            } else {
                                step = 6
                            }

                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text("Next", color = Color(0xFF134B2E), fontSize = 20.sp)
                    }
                }
            }


            6 -> {
                // Step 6: Password

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    Text(
                        text = "Choose a password",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF00241B),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            passwordError = null
                        },
                        label = {
                            Text(
                                "Password",
                                color = Color(0xFF00241B),
                                fontSize = 17.sp
                            )
                        },
                        singleLine = true,
                        isError = passwordError != null,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            val icon =
                                if (showPassword) Icons.Filled.Visibility else Icons.Default.VisibilityOff
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = "Toggle Password Visibility"
                                )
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
                            text = passwordError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(15.dp))

                    // Confirm Password
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            confirmPasswordError = null
                        },
                        label = {
                            Text(
                                "Confirm Password",
                                color = Color(0xFF00241B),
                                fontSize = 17.sp
                            )
                        },
                        singleLine = true,
                        isError = confirmPasswordError != null,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00241B),
                            unfocusedBorderColor = Color(0xFF00241B),
                            cursorColor = Color(0xFF00241B)
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                    if (confirmPasswordError != null) {
                        Text(
                            text = confirmPasswordError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { step = 5 },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text(
                            "Previous",
                            color = Color(0xFF134B2E),
                            fontSize = 20.sp
                        )
                    }

                    Button(
                        onClick = {
                            if (password.length < 6 || !password.any { it.isDigit() }) {
                                passwordError =
                                    "Password must be at least 6 characters and include a number"
                                return@Button
                            }

                            if (password != confirmPassword) {
                                confirmPasswordError = "Passwords do not match"
                                return@Button
                            }
                            step = 7
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text(
                            "Next",
                            color = Color(0xFF134B2E),
                            fontSize = 20.sp
                        )
                    }
                }
            }

            7 -> {
                // Step 7: traveler type

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    Text(
                        text = "What Do You Call Yourself",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF00241B),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    typeTravelerOptions.forEach { option ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(
                                2.dp,
                                if (typeTraveler == option) Color(0xFFB46A0F) else Color(
                                    0xFF00241B
                                )
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (typeTraveler == option) Color(0xFFB46A0F) else Color(
                                    0xFF00241B
                                )
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable { typeTraveler = option }
                        ) {
                            Text(
                                text = option,
                                fontSize = 17.sp,
                                color = Color.White,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { step = 6 },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text(
                            "Previous",
                            color = Color(0xFF134B2E),
                            fontSize = 20.sp
                        )
                    }

                    Button(
                        onClick = { step = 8 },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text(
                            "Next",
                            color = Color(0xFF134B2E),
                            fontSize = 20.sp
                        )
                    }
                }
            }

            8 -> {
                // Step 9: What Destination?

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    Text(
                        text = "What do you love?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF00241B),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    destinationOptions.forEach { option ->
                        val isSelected = favoriteDestinations.contains(option)
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(
                                2.dp,
                                if (isSelected) Color(0xFFB46A0F) else Color(
                                    0xFF00241B
                                )
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFFB46A0F) else Color(
                                    0xFF00241B
                                )
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable {
                                    favoriteDestinations = if (isSelected) {
                                        favoriteDestinations - option
                                    } else {
                                        favoriteDestinations + option
                                    }
                                }
                        ) {
                            Text(
                                text = option,
                                fontSize = 17.sp,
                                color = Color.White,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { step = 7 },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text(
                            "Previous",
                            color = Color(0xFF134B2E),
                            fontSize = 20.sp
                        )
                    }

                    Button(
                        onClick = { step = 9 },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text(
                            "Next",
                            color = Color(0xFF134B2E),
                            fontSize = 20.sp
                        )
                    }
                }
            }

            9 -> {
                // Step 10: Welcome message

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    Text(
                        text = "Hi, $nickname",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color(0xFF00241B),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    Text(
                        text = "Welcome",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF00241B),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    Text(
                        text = "You’ll find out how it’s easy to enjoy a new adventure with our application.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF00241B),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = {
                            val user = mutableProfile.value

                            if (!registeringWithGoogle) {
                                user.email = email
                            }

                            //TODO: HERE IS MISSING TO SAVE SELECTEDoption and birthday
                            user.type = typeTraveler!!
                            user.favoriteDestinations = favoriteDestinations

                            if (!registeringWithGoogle) {
                                viewModel.registerWithEmailPassword(
                                    email = email,
                                    password = password,
                                    onSuccess = {
                                        coroutineScope.launch {
                                            try {
                                                user.id = Firebase.auth.currentUser!!.uid
                                                loggedUser = user
                                                UserRepository.createUser(user)
                                                navController.navigate("home/0") {
                                                    popUpTo("login") { inclusive = true }
                                                }
                                            } catch (e: Exception) {
                                                Log.e("RegisterForm", "User creation failed", e)
                                            }
                                        }
                                    },
                                    onError = { _ ->
                                        Log.e("RegisterForm", "User creation failed")
                                    }
                                )
                            } else {
                                //Only creating user and not registering
                                coroutineScope.launch {
                                    try {
                                        user.id = Firebase.auth.currentUser!!.uid
                                        user.email = Firebase.auth.currentUser!!.email!!
                                        loggedUser = user
                                        UserRepository.createUser(user)
                                        navController.navigate("home/0") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    } catch (e: Exception) {
                                        Log.e("RegisterForm", "User creation failed", e)
                                    }
                                }
                            }


                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB46A0F)
                        )
                    ) {
                        Text(
                            "Find Your First Journey",
                            color = Color(0xFF134B2E),
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }
    }

}

@Composable
fun DateOfBirthPicker(
    selectedDay: Int,
    selectedMonth: Int,
    selectedYear: Int,
    onDaySelected: (Int) -> Unit,
    onMonthSelected: (Int) -> Unit,
    onYearSelected: (Int) -> Unit
) {
    val days = (1..31).toList()
    val months = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )
    val years = (1900..2025).toList()

    val itemHeight = 40.dp
    val visibleItems = 3

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(itemHeight * visibleItems)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        PickerColumn(
            items = days.map { it.toString() },
            selectedIndex = selectedDay - 1,
            onIndexSelected = { onDaySelected(days[it]) },
            itemHeight = itemHeight,
            highlightColor = Color(0xFFB46A0F)
        )
        PickerColumn(
            items = months,
            selectedIndex = selectedMonth,
            onIndexSelected = { onMonthSelected(it) },
            itemHeight = itemHeight,
            highlightColor = Color(0xFFB46A0F)
        )
        PickerColumn(
            items = years.map { it.toString() },
            selectedIndex = selectedYear - years.first(),
            onIndexSelected = { onYearSelected(years[it]) },
            itemHeight = itemHeight,
            highlightColor = Color(0xFFB46A0F)
        )
    }
}

@Composable
fun PickerColumn(
    items: List<String>,
    selectedIndex: Int,
    onIndexSelected: (Int) -> Unit,
    itemHeight: Dp,
    highlightColor: Color = MaterialTheme.colorScheme.primary
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    // Center the selected item by scrolling with half item offset
    LaunchedEffect(selectedIndex) {
        coroutineScope.launch {
            val offsetPx = with(density) { itemHeight.roundToPx() }
            listState.animateScrollToItem(
                index = selectedIndex,
                scrollOffset = offsetPx / 2  // ✅ shift upward to center
            )
        }
    }

    Box(
        modifier = Modifier
            .width(80.dp)
            .height(itemHeight * 3)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = itemHeight),  // padding = 1 item above & below
            verticalArrangement = Arrangement.Top
        ) {
            itemsIndexed(items) { index, item ->
                val isSelected = index == selectedIndex
                val textAlpha = if (isSelected) 1f else 0.5f
                val textStyle = if (isSelected) {
                    MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = highlightColor
                    )
                } else {
                    MaterialTheme.typography.bodyMedium.copy(
                        color = highlightColor.copy(alpha = textAlpha)
                    )
                }

                Box(
                    modifier = Modifier
                        .height(itemHeight)
                        .fillMaxWidth()
                        .clickable { onIndexSelected(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = item, style = textStyle)
                }
            }
        }

        // Highlight box to indicate selected item
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(itemHeight)
                .border(2.dp, highlightColor, RoundedCornerShape(8.dp))
        )
    }
}
