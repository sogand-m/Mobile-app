package com.example.travelapp3.ui

import FirebaseStorageHelper
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.travelapp3.model.TravelReview
import com.example.travelapp3.repository.TravelReviewsRepository
import com.example.travelapp3.viewModel.TravelReviewViewModel
import com.example.travelapp3.viewModel.loggedUser
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTravelReviewView(
    navController: NavHostController,
    reviewId: String?,
    proposalId: String,
    viewModel: TravelReviewViewModel = viewModel()
) {
    var existingReview: TravelReview? = null

    val title = remember { mutableStateOf(existingReview?.title ?: "") }
    val description = remember { mutableStateOf(existingReview?.description ?: "") }
    val rating = remember { mutableIntStateOf(existingReview?.rating ?: 3) }
    val imageUris = remember { mutableStateOf(existingReview?.imageUris ?: emptyList()) }
    val tips = remember { mutableStateOf(existingReview?.tips ?: emptyList()) }

    LaunchedEffect(existingReview) {
        if (reviewId == null) return@LaunchedEffect
        existingReview = TravelReviewsRepository().getByReviewIdAwait(reviewId)
        existingReview.let { review ->
            title.value = review.title
            description.value = review.description
            rating.intValue = review.rating
            tips.value = review.tips
            imageUris.value = review.imageUris
        }
    }

    val coroutineScope = rememberCoroutineScope()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        uris.forEach {
            FirebaseStorageHelper.uploadProfilePicture(
                imageUri = it,
                userId = FirebaseAuth.getInstance().currentUser?.uid ?: "anonymous",
                onSuccess = { downloadUrl ->
                    Log.d("UPLOAD", "Immagine caricata! URL: $downloadUrl")
                    if(downloadUrl != null){
                        imageUris.value += downloadUrl
                    }
                },
                onFailure = { error ->
                    Log.e("UPLOAD", "Errore durante l'upload", error)
                }
            )
        }
    }

    val tipInput = remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("New trip review") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val review = TravelReview(
                            id = existingReview?.id ?: "",
                            travelProposalId = proposalId,
                            creatorId = loggedUser!!.id,
                            title = title.value,
                            description = description.value,
                            rating = rating.intValue,
                            imageUris = imageUris.value,
                            tips = tips.value
                        )
                        coroutineScope.launch {
                            if (existingReview != null) {
                                viewModel.update(review) {
                                }
                            } else {
                                viewModel.save(review) {
                                }
                            }
                            navController.popBackStack()
                        }

                    }) {
                        Icon(Icons.Default.Check, contentDescription = "Submit")
                    }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    val review = TravelReview(
                        id = existingReview?.id ?: "",
                        travelProposalId = proposalId,
                        creatorId = loggedUser!!.id,
                        title = title.value,
                        description = description.value,
                        rating = rating.intValue,
                        imageUris = imageUris.value,
                        tips = tips.value
                    )
                    coroutineScope.launch {
                        if (existingReview != null) {
                            viewModel.update(review) {
                            }
                        } else {
                            viewModel.save(review) {
                            }
                        }
                        navController.popBackStack()
                    }
                    navController.popBackStack()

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
                Text("Publish")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Rating", fontSize = 16.sp)
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(5) { index ->
                    IconButton(onClick = { rating.intValue = index + 1 }) {
                        Icon(
                            imageVector = if (index < rating.intValue) Icons.Filled.Star else Icons.Outlined.Star,
                            contentDescription = "Star ${index + 1}",
                            tint = if (index < rating.intValue) Color(0xFFFFD700) else Color.Gray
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

            Text("Tips (optional)", style = MaterialTheme.typography.titleMedium)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = tipInput.value,
                    onValueChange = { tipInput.value = it },
                    label = { Text("Enter a tip") },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        val newTip = tipInput.value.trim()
                        if (newTip.isNotEmpty()) {
                            tips.value += newTip
                            tipInput.value = ""
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF496E5B),
                        contentColor = Color.White
                    ),
                ) {
                    Text("+")
                }
            }

            if (tips.value.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tips.value.forEach { tip ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "• $tip",
                                fontSize = 14.sp,
                                color = Color.DarkGray,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    tips.value -= tip
                                }
                            ) {
                                Text("✕", color = Color.Red)
                            }
                        }
                    }
                }
            }



            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedButton(onClick = { launcher.launch("image/*") }) {
                    Icon(Icons.Default.Add, contentDescription = "Pick images", tint = Color(0xFF496E5B))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add pictures", color = Color(0xFF496E5B))
                }
            }

            if (imageUris.value.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    items(imageUris.value, key = {it}) { path ->
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                        ) {
                            AsyncImage(
                                model = path,
                                contentDescription = "Selected Image",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                            )

                            IconButton(
                                onClick = {
                                    imageUris.value -= path
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .background(Color.White.copy(alpha = 0.7f), shape = CircleShape)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Remove Image", tint = Color.Black)
                            }
                        }
                    }
                }
            }


        }
    }
}