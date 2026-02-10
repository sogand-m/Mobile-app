package com.example.travelapp3.ui

import android.util.Log
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.travelapp3.model.TravelProposal
import com.example.travelapp3.model.User
import com.example.travelapp3.model.UserReview
import com.example.travelapp3.viewModel.ProposalListViewModel
import com.example.travelapp3.viewModel.UserReviewViewModel
import com.example.travelapp3.viewModel.loggedUser
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun ProfileScreen(
    profile: User,
    navHostController: NavHostController,
    proposalViewModel: ProposalListViewModel,
    showTopBar: Boolean = true
) {
    val context = LocalContext.current
    val today = LocalDate.now()
    val allProposals = proposalViewModel.proposals.collectAsState().value

    // Load proposals from the DB only if the list is empty
    LaunchedEffect(allProposals) {
        if (allProposals.isEmpty()) {
            proposalViewModel.loadProposals(context)
        }
    }

    val sharedPastTravelExists = allProposals.any { proposal ->
        proposal.endDate.isBefore(today) &&
                proposal.participants.any { it == loggedUser!!.id } &&
                proposal.participants.any { it == profile.id }
    }
    Log.d("AllProposals", "All Proposals: $allProposals")
    val pastProposals = allProposals.filter {
        it.endDate.isBefore(today) && (
                it.creatorId == profile.id || it.participants.any { p -> p == profile.id }
                )
    }

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (showTopBar) {
                CustomAppBar(
                    title = "Profile",
                    navController = navHostController,
                    showBackButton = true,
                    actions = {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(45.dp)
                                .background(Color(0xFF2D6D72), shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ){
                            IconButton(onClick = { navHostController.navigate("notifications") }) {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = "Notification",
                                    tint = Color.White
                                )
                            }
                        }
                        if (profile.id == loggedUser!!.id) {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(45.dp)
                                    .background(Color(0xFF2D6D72), shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ){
                                IconButton(onClick = { navHostController.navigate("edit_profile") }) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = "Edit",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        val topPadding = if (showTopBar) innerPadding else PaddingValues(0.dp)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(topPadding),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                LaunchedEffect(Unit) {
                    println("TODAY IS: $today")
                    allProposals.forEach {
                        println("Proposal: ${it.title}, Ends: ${it.endDate}, Past: ${it.endDate.isBefore(today)}")
                    }
                }
            }

            item {
                UserInfoSection(profile, 106)
            }

            item {
                PastExperiencesSection(navHostController, pastProposals)
            }

            item {
                HorizontalDivider(
                    modifier = Modifier
                        .padding(vertical = 8.dp, horizontal = 40.dp),
                    thickness = 1.dp,
                    color = Color(0xFFE1E9E5)
                )
            }

            item {
                ReviewsSection(
                    navController = navHostController,
                    profile = profile,
                    sharedPastTravelExists = sharedPastTravelExists
                )
            }
        }
    }
}

@Composable
fun LogoutButton(navController: NavHostController) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFA51719))
            .clickable {
                Firebase.auth.signOut()
                loggedUser = null
                navController.navigate("welcome") {
                    popUpTo("home/0") { inclusive = true }
                }
            }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Logout",
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
        )
    }
}


@Composable
fun UserInfoSection(profile: User, size: Int) {
    Row (
        modifier = Modifier
            .padding(15.dp)
    ){
        Column {
            val name = getInitials(profile.fullName)
            Box(
                modifier = Modifier
                    .clip(
                        CircleShape
                    )
                    .background(color = Color.Gray)
                    .size(size.dp)

            ) {
                if (profile.imageURL == null) {
                    Text(name, modifier = Modifier.align(alignment = Alignment.Center))
                } else {
                    AsyncImage(
                        model = profile.imageURL,
                        contentDescription = "ProfilePhoto",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Column(modifier = Modifier.padding(start = 30.dp, top = 20.dp)) {
            Text(
                text = profile.nickname,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )



            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF496E5B).copy(alpha = 0.3f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ){
                Text(
                    text = profile.type,
                    fontSize = 14.sp,
                    color = Color.Gray

                )
            }
        }
    }

    Row (modifier = Modifier.padding(start = 15.dp)){
        Text(
            text = profile.bio,
            fontSize = 15.sp,
            color = Color.Gray,
            modifier = Modifier.padding(top = 20.dp, start = 5.dp)
        )
    }
}

@Composable
fun PastExperiencesSection(
    navController: NavHostController,
    pastProposals: List<TravelProposal>
){
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp, horizontal = 15.dp),
        horizontalAlignment = Alignment.Start
    ){
        Text(
            text = "Past Experiences",
            style = MaterialTheme.typography.titleSmall,
            color = Color.Gray,
            modifier = Modifier.padding(top = 24.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (pastProposals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 35.dp, bottom = 35.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No Trip yet",
                    color = Color.Gray,
                    fontSize = 16.sp
                )
            }
        }else{
            LazyRow(
                contentPadding = PaddingValues(0.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(pastProposals, key = { it.id }) { proposal ->
                    TravelPastProposalCard (
                        proposal = proposal,
                        onClick = {
                            navController.navigate("travelProposalDetails/${proposal.id}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ReviewsHeader() {
    Text(
        text = "Reviews",
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = Color.Gray,
    )
}

@Composable
fun AddReviewButton(userId: String, navHostController: NavHostController) {
    Text(
        text = "Add Review",
        style = MaterialTheme.typography.bodySmall,
        color = Color(0xFF496E5B),
        modifier = Modifier
            .clickable {
                navHostController.navigate("addUserReview/$userId")
            }
            .padding(4.dp),
        textDecoration = TextDecoration.Underline
    )
}

@Composable
fun ReviewsSection(
    navController: NavHostController,
    profile: User,
    sharedPastTravelExists: Boolean
    ) {
    val reviewViewModel : UserReviewViewModel = viewModel()
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(key1 = profile.id) {
        reviewViewModel.load(profile.id)
    }

    val reviewsState = reviewViewModel.userReviews.collectAsState()
    val reviews = reviewsState.value

    val isOwnProfile = profile.id == loggedUser?.id
    val alreadyReviewed = reviews.any {
        it.reviewedUserId == profile.id && it.creatorId == loggedUser!!.id
    }
    val canAddReview = sharedPastTravelExists && !alreadyReviewed

    val reviewToDelete = remember { mutableStateOf<UserReview?>(null) }
    val showDeleteDialog = remember { mutableStateOf(false) }

    Column (
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp)
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.Start) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ReviewsHeader()
            if (!isOwnProfile && canAddReview) {
                AddReviewButton(profile.id, navController)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        reviews.forEach {review->
            Log.i("Reviews", "Review: ${review.id}, Creator: ${review.creatorId}, Reviewed User: ${review.reviewedUserId}")
            ReviewCard(
                review = review,
                navController = navController,
                modifier = Modifier.padding(bottom = 8.dp),
                onEditClick = if (review.creatorId == loggedUser!!.id) {
                    { navController.navigate("editUserReview/${review.id}") }
                } else null,
                onDeleteClick = if (review.creatorId == loggedUser!!.id) {
                    {
                        reviewToDelete.value = review
                        showDeleteDialog.value = true
                    }
                } else null
            )
        }

    }
    if (showDeleteDialog.value && reviewToDelete.value != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog.value = false },
            title = { Text("Confirm Deletion") },
            text = { Text("Are you sure you want to delete this review?") },
            confirmButton = {
                TextButton(onClick = {
                    val id = reviewToDelete.value!!.id
                    coroutineScope.launch {
                        reviewViewModel.delete(id)
                    }
                    showDeleteDialog.value = false

                    }){
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog.value = false }) {
                    Text("Cancel")
                }
            }
        )
    }

}

fun getInitials(fullName: String): String{
    val nameParts = fullName.trim().split("\\s+".toRegex())
    val name = if (nameParts.size >= 2) {
        "${nameParts[0].first()}${nameParts[1].first()}"
    } else {
        nameParts[0].first().toString()
    }
    return name
}