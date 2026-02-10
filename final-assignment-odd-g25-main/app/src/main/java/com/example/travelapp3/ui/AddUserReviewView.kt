package com.example.travelapp3.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.travelapp3.model.UserReview
import com.example.travelapp3.repository.UserRepository
import com.example.travelapp3.viewModel.UserReviewViewModel
import com.example.travelapp3.viewModel.loggedUser
import kotlinx.coroutines.launch
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddUserReviewView(
    navController: NavHostController,
    reviewedUserId: String,
    existingReview: UserReview? = null
) {
    val viewModel: UserReviewViewModel = viewModel()
    val coroutineScope = rememberCoroutineScope()

    val title = remember { mutableStateOf(existingReview?.title ?: "") }
    val description = remember { mutableStateOf(existingReview?.description ?: "") }
    val ratingState = remember { mutableIntStateOf(existingReview?.rating ?: 3) }

    val isEditMode = existingReview != null

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(if (isEditMode) "Edit review" else "New travel buddy review")
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val review = UserReview(
                            id = existingReview?.id ?: "",
                            reviewedUserId = reviewedUserId,
                            creatorId = loggedUser!!.id,
                            title = title.value,
                            description = description.value,
                            rating = ratingState.value
                        )
                        coroutineScope.launch {
                            if (isEditMode) {
                                viewModel.update(review) {
                                    navController.popBackStack()
                                }
                            } else {
                                viewModel.save(review) {
                                    navController.popBackStack()
                                }
                            }
                        }
                    }) {
                        Icon(Icons.Default.Check, contentDescription = if (isEditMode) "Update" else "Publish")
                    }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    val review = UserReview(
                        id = existingReview?.id ?: "",
                        reviewedUserId = reviewedUserId,
                        creatorId = loggedUser!!.id,
                        title = title.value,
                        description = description.value,
                        rating = ratingState.value
                    )
                    coroutineScope.launch {
                        if (isEditMode) {
                            viewModel.update(review) {
                                navController.popBackStack()
                            }
                        } else {
                            viewModel.save(review) {
                                navController.popBackStack()
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF496E5B),
                    contentColor = Color.White
                ),
            ) {
                Text(if (isEditMode) "Update" else "Publish")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text("Rating", fontSize = 16.sp)
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(5) { index ->
                    IconButton(onClick = { ratingState.value = index + 1 }) {
                        Icon(
                            imageVector = if (index < ratingState.value) Icons.Filled.Star else Icons.Outlined.Star,
                            contentDescription = "Star ${index + 1}",
                            tint = if (index < ratingState.value) Color(0xFFFFD700) else Color.Gray
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title.value,
                onValueChange = { title.value = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description.value,
                onValueChange = { description.value = it },
                label = { Text("Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )
        }
    }
}
