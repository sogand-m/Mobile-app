package com.example.travelapp3.ui

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.travelapp3.model.Review
import com.example.travelapp3.model.TravelReview
import com.example.travelapp3.model.User
import com.example.travelapp3.viewModel.UserViewModel
import java.io.File

@Composable
fun ReviewCard(
    review: Review,
    modifier: Modifier = Modifier,
    navController: NavHostController,
    onEditClick: (() -> Unit)? = null,
    onImageClick: ((List<String>, Int)->Unit)? = null,
    onDeleteClick: (()-> Unit)? = null
) {
    val showFullScreen = remember { mutableStateOf(false) }
    val selectedImageIndex = remember { mutableIntStateOf(0) }

    val userViewModel: UserViewModel = viewModel()
    val creatorState = remember { mutableStateOf<User?>(null) }
    val creator = creatorState.value

    LaunchedEffect(review.creatorId) {
        val retrieved_user = userViewModel.getUserById(review.creatorId)
        if(retrieved_user != null){
            creatorState.value = retrieved_user
        }
        else{
            Log.e("ReviewCard", "User with ID ${review.creatorId} not found.")
        }
    }

    if (creator == null) {
        return
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable{
                            navController.navigate("profileView/${review.creatorId}")
                        }
                    ) {
                    if (creator.imageURL == null) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.Gray),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = getInitials(creator.fullName),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        AsyncImage(
                            model = creator.imageURL,
                            contentDescription = "Reviewer Image",
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                        )
                    }

                    Text(
                        text = creator.nickname,
                        fontWeight = FontWeight.Normal,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(start = 12.dp)
                    )

                    RatingBar(
                        rating = review.rating,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = review.title,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(4.dp))


                Text(
                    text = review.description,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )

                if (review is TravelReview && review.tips.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Tips:",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Column {
                        review.tips.forEach { tip ->
                            Text(
                                text = "• $tip",
                                fontSize = 14.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))


                if (review is TravelReview && review.imageUris.isNotEmpty()) {
                    val imagesToShow = review.imageUris.take(3)
                    val remainingCount = review.imageUris.size - imagesToShow.size
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ){
                        imagesToShow.forEachIndexed { index, path ->
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable{
                                        onImageClick?.invoke(review.imageUris, index)
                                    }
                            ){
                                AsyncImage(
                                    model = File(path).toUri(),
                                    contentDescription = "Review image",
                                    modifier = Modifier.fillMaxSize()
                                )
                                if(index == imagesToShow.lastIndex && remainingCount > 0){
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.5f)),
                                        contentAlignment = Alignment.Center
                                    ){
                                        Text(
                                            text = "+$remainingCount",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp
                                        )
                                    }
                                }
                            }
                        }
                    }


                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            if (showFullScreen.value && review is TravelReview) {
                val pagerState = rememberPagerState(
                    initialPage = selectedImageIndex.intValue,
                    pageCount = { review.imageUris.size }
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .clickable { showFullScreen.value = false }
                ) {
                    HorizontalPager(state = pagerState) { page ->
                        val uri = File(review.imageUris[page]).toUri()
                        AsyncImage(
                            model = uri,
                            contentDescription = "Fullscreen Image",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }

                    IconButton(
                        onClick = { showFullScreen.value = false },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .background(Color.White.copy(alpha = 0.6f), shape = CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.Black
                        )
                    }
                }

            }
            if(onEditClick != null){
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 40.dp, top = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Review",
                        tint = Color.Gray
                    )
                }
            }
            if(onDeleteClick != null){
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Review",
                        tint = Color.Red
                    )
                }
            }
        }
    }
}


@Composable
fun RatingBar(
    rating: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
    ) {
        repeat(5) { index ->
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Rating Star",
                tint = if (index < rating) Color(0xFFFFD700) else Color.LightGray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}