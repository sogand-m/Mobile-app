package com.example.travelapp3.ui

import TravelReviewCard
import android.content.Context
import android.util.Log
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Euro
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.travelapp3.viewModel.TravelProposalViewModel
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.example.travelapp3.data.ReviewStorageHelper
import com.example.travelapp3.model.TravelProposal
import com.example.travelapp3.model.TravelReview
import com.example.travelapp3.model.User
import com.example.travelapp3.repository.TravelReviewsRepository
import com.example.travelapp3.repository.UserRepository
import com.example.travelapp3.viewModel.ProposalListViewModel
import com.example.travelapp3.viewModel.UserViewModel
import com.example.travelapp3.viewModel.loggedUser
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowTravelProposalDetails(
    navHostController: NavHostController,
    proposal: TravelProposal,
    proposalViewModel: TravelProposalViewModel,
    proposalListViewModel: ProposalListViewModel
) {
    val imagePath = proposalViewModel.imagePath.collectAsState().value
    val userCreator by remember { mutableStateOf<User?>(null) }
    val title = proposal.title
    val startDate = proposal.startDate
    val endDate = proposal.endDate
    val isPast = endDate.isBefore(LocalDate.now())

    val dateFormatter = DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH)
    val itinerary = proposalViewModel.itinerary.collectAsState().value
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val isLargeScreen = screenWidth > 360
    val dateFontSize = if (isLargeScreen) 12.sp else 8.sp
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val peekHeight = screenHeight * 0.4f
    val fullHeight = screenHeight * 0.7f
    val context = LocalContext.current
    val showDeleteDialog = remember { mutableStateOf(false) }
    val scaffoldState = rememberBottomSheetScaffoldState()
    val sheetState = scaffoldState.bottomSheetState
    val isOwnedByUser =  (proposalViewModel.creatorId.collectAsState().value == loggedUser!!.id);
    val participants = proposalViewModel.participants.collectAsState().value
    val pending = proposalViewModel.pendingParticipants.collectAsState().value
    val rejected = proposalViewModel.rejectedParticipants.collectAsState().value
    val showConfirmationCard = remember { mutableStateOf(false) }
    val id = proposalViewModel.id.collectAsState().value
    var peopleCount by remember { mutableStateOf(1) }
    val showParticipantsSheet = remember{ mutableStateOf(false) }
    val reviews = remember { mutableStateOf(emptyList<TravelReview>()) }

    val statusText = when {
        participants.contains(loggedUser!!.id) && isPast && reviews.value.any { it.creatorId == loggedUser!!.id } -> "You have already left a review"
        participants.contains(loggedUser!!.id) && isPast -> "Leave a review"
        participants.contains(loggedUser!!.id) -> "You are in the group"
        pending.contains(loggedUser!!.id) -> "You have sent a request"
        rejected.contains(loggedUser!!.id) -> "You have been rejected"
        else -> "Join the travel group"
    }
    val creator = proposalListViewModel.creators[proposal.creatorId]

    LaunchedEffect(proposal.creatorId) {
        if (creator == null) {
            proposalListViewModel.loadCreator(proposal.creatorId)
        }
        reviews.value = TravelReviewsRepository().getByTravelIdAwait(proposal.id)
        Log.d("Reviews", reviews.value.toString())
    }



    Scaffold(
        topBar = {
            DetailScreenAppBar(
                proposalViewModel = TravelProposalViewModel(proposal),
                navController = navHostController,
                onBackClick = { navHostController.popBackStack() }
            )

        }
    ){ innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {

            AsyncImage(
                model = imagePath,
                contentDescription = "Travel proposal background",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(screenHeight * 0.7f)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.1f))
            )

            val fraction = when (sheetState.currentValue) {
                SheetValue.PartiallyExpanded -> 0.03f
                SheetValue.Expanded -> 1.2f
                else -> 0f
            }

            val animatedOffset by animateDpAsState(
                targetValue = peekHeight + (fullHeight - peekHeight) * fraction,
                label = "sheetTopOffset"
            )

            Column(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = 24.dp.roundToPx(),
                            y = (screenHeight - animatedOffset - 128.dp).roundToPx() // position above sheet
                        )
                    }
                    .background(Color(0x33000000), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                if (userCreator != null) {
                    Text(
                        text = proposalViewModel.eventType.collectAsState().value.toString() + " event\nCreated by: " + (userCreator as User).nickname,
                        color = Color.Gray,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                    )
                }

                Text(
                    text = "${startDate.format(dateFormatter)} - ${endDate.format(dateFormatter)}",
                    fontSize = dateFontSize,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (creator != null) {
                    Row(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .wrapContentWidth()
                            .clickable {
                                navHostController.navigate("profileView/${creator.id}")
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AsyncImage(
                            model = creator.imageURL,
                            contentDescription = "Creator image",
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .border(1.dp, Color.White, CircleShape)
                        )

                        Text(
                            text = creator.nickname,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }
            }

            BottomSheetScaffold(
                scaffoldState = scaffoldState,
                sheetPeekHeight = peekHeight,
                sheetContainerColor = Color.White,
                sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                sheetContent = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(fullHeight)
                    ){
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                                .padding(bottom = 80.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 40.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ){
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        //modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(Color(0xFF2D6D72), shape = CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = "Location Icon",
                                                tint = Color.White,
                                                modifier = Modifier
                                                    .size(35.dp)
                                                    .padding(top = 5.dp)
                                            )
                                        }

                                        Column (
                                            modifier = Modifier.padding(start = 5.dp)
                                        ){
                                            Text(
                                                text = "Location",
                                                color = Color(0xB32D6D72),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Normal
                                            )

                                            Text(
                                                text = proposalViewModel.location.collectAsState().value,
                                                color = Color(0xFF496E5B),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Row(
                                        //modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(Color(0xFF2D6D72), shape = CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Euro,
                                                contentDescription = "Location Icon",
                                                tint = Color.White,
                                                modifier = Modifier
                                                    .size(30.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(6.dp))

                                        Column {
                                            Text(
                                                text = "Price",
                                                color = Color(0xB32D6D72),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Normal
                                            )

                                            Text(
                                                text = "€${proposal.price}",
                                                fontSize = 16.sp,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF496E5B)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = proposalViewModel.description.collectAsState().value,
                                color = Color.Gray,
                                fontSize = 18.sp,
                                modifier = Modifier.padding(bottom = 20.dp)
                            )

                            Text(
                                text = "Itinerary",
                                color = Color.Black,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            itinerary.forEach { stopover ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp, horizontal = 12.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(4.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = stopover.location,
                                                color = Color(0xFF496E5B),
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            AssistChip(
                                                onClick = {},
                                                label = {
                                                    Text(
                                                        if (stopover.canExploreFreely) "Self-Guided" else "Group Only",
                                                        fontSize = 12.sp
                                                    )
                                                },
                                                colors = AssistChipDefaults.assistChipColors(
                                                    containerColor = if (stopover.canExploreFreely) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                                    labelColor = if (stopover.canExploreFreely) Color(0xFF2E7D32) else Color(0xFFC62828)
                                                )
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            text = "${startDate.format(dateFormatter)} - ${endDate.format(dateFormatter)}",
                                            color = Color.Gray,
                                            fontSize = 13.sp
                                        )

                                        if(stopover.suggestedActivities.isNotEmpty()){
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = "Activities:",
                                                color = Color.Black,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp
                                            )
                                            stopover.suggestedActivities.forEach { act ->
                                                Text("• ${act.name}", color = Color(0xFF496E5B), fontSize = 14.sp)
                                                Text(act.description, color = Color.Gray, fontSize = 13.sp)
                                                Spacer(modifier = Modifier.height(4.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            BadgedBox(
                                badge = {
                                    if (proposalViewModel.isOwnedByUser.collectAsState().value && proposalViewModel.pendingParticipants.collectAsState().value.isNotEmpty()) {
                                        Badge {
                                            Text(text = proposalViewModel.pendingParticipants.collectAsState().value.size.toString())
                                        }
                                    }
                                }
                            ) {
                                StatButton(
                                    title = "Participants",
                                    value = proposalViewModel.participants.collectAsState().value.size.toString() + " / " + proposalViewModel.groupSize.collectAsState().value.toInt().toString(),
                                    onClick = {
                                    if (isOwnedByUser || endDate.isBefore(LocalDate.now()) ) {
                                       navHostController.navigate("manageParticipantsRequests/${proposal.id}")
                                    }
                                }
                                )
                            }

                            TravelReviewSection(
                                reviews=  reviews.value,
                                navController = navHostController,
                            )

                        }
                    }
                }
            ) {
                // No content needed
            }

            Box (
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ){
                if (!isOwnedByUser) {
                    Button(
                        onClick = {
                            when {
                                participants.contains(loggedUser!!.id) && isPast && reviews.value.any { it.creatorId == loggedUser!!.id } -> {
                                    // already reviewed
                                }

                                participants.contains(loggedUser!!.id) && isPast ->{
                                    navHostController.navigate("addTravelReview/${proposal.id}")
                                }
                                participants.contains(loggedUser!!.id) -> {
                                    // already joined
                                }

                                pending.contains(loggedUser!!.id) -> {
                                    // already requested
                                    proposalViewModel.cancelRequest(loggedUser!!.id)
                                }

                                rejected.contains(loggedUser!!.id) -> {
                                    // rejected
                                }

                                else -> {
                                    showConfirmationCard.value = true
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF496E5B))
                    ) {
                        Text(text = statusText, color = Color.White, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    if (showConfirmationCard.value) {
                        Box(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Card(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(30.dp),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(4.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF496E5B))
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        "RESERVE PARTICIPATION",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        "For how many people do you want to apply?",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFFD7E4DD)
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))

                                    PeopleSelector(
                                        count = peopleCount,
                                        onIncrease = { peopleCount++ },
                                        onDecrease = { if (peopleCount > 1) peopleCount-- }
                                    )

                                    Spacer(modifier = Modifier.height(30.dp))

                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Button(
                                            onClick = {
                                                showConfirmationCard.value = false
                                            },
                                            modifier = Modifier
                                                .padding(end = 20.dp)
                                                .weight(1f)
                                                .height(38.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(
                                                    0x80FAFFFC
                                                )
                                            ),
                                        ) {
                                            Text(
                                                "Cancel",
                                                color = Color.White
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                proposalViewModel.joinGroup(loggedUser!!.id)
                                                showConfirmationCard.value = false
                                            },
                                            modifier = Modifier
                                                .padding(start = 20.dp)
                                                .weight(1f)
                                                .height(38.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(
                                                    0xFF4E878C
                                                )
                                            )
                                        ) {
                                            Text("Confirm")
                                        }
                                    }
                                }
                            }
                        }
                    }

                }

                if (isOwnedByUser) {
                    Button(
                        onClick = { showDeleteDialog.value = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Delete travel proposal", color = Color.White, fontSize = 16.sp)
                    }

                    if (showDeleteDialog.value) {
                        AlertDialog(
                            onDismissRequest = { showDeleteDialog.value = false },
                            title = { Text("Confirm Deletion") },
                            text = { Text("Are you sure you want to delete this travel proposal? This action cannot be undone.") },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        proposalListViewModel.deleteProposal(context, id)
                                        showDeleteDialog.value = false
                                        navHostController.popBackStack()
                                    }
                                ) {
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
            }
        }
    }
}


@Composable
fun StatButton(
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF496E5B),
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .padding(vertical = 20.dp, horizontal = 12.dp)
            .width(120.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, color = Color.White, fontSize = 12.sp)
            Text(text = value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PeopleSelector(
    count: Int,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = { if (count > 1) onDecrease() },
            enabled = count > 1
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color(0xFF4E878C), shape = CircleShape),
                contentAlignment = Alignment.Center
            ){
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Remove",
                    tint = Color.White
                )
            }
        }

        Text(
            text = "$count",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp),
            color = Color.White
        )

        IconButton(onClick = onIncrease) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color(0xFF4E878C), shape = CircleShape),
                contentAlignment = Alignment.Center
            ){
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add",
                    tint = Color.White
                )
            }
        }
    }
}


@ExperimentalMaterial3Api
@Composable
fun DetailScreenAppBar(
    navController: NavHostController,
    proposalViewModel: TravelProposalViewModel,
    onBackClick: () -> Unit
) {
    val isOwnedByUser by proposalViewModel.isOwnedByUser.collectAsState()
    TopAppBar(
        title = {},
        navigationIcon = {
            Box(
                modifier = Modifier
                    .padding(horizontal = 15.dp)
                    .size(45.dp)
                    .background(Color(0x80D9D9D9), shape = CircleShape),
                contentAlignment = Alignment.Center
            ){
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBackIosNew,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            navigationIconContentColor = Color.White
        ),
        actions = {
                if (isOwnedByUser) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(45.dp)
                            .background(Color(0x80D9D9D9), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ){
                        IconButton(onClick = { navController.navigate("editTravelProposal/${proposalViewModel.id.value}") }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White)
                    }
                }
            }
        }
    )
}

@Composable
fun TravelReviewSection(
    reviews: List<TravelReview>,
    navController: NavHostController
) {
    val rs = remember { mutableStateOf(emptyList<TravelReview>()) }
    rs.value = reviews;
    val scope = rememberCoroutineScope();
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Travel Reviews",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items (rs.value.toList()) { review ->
                TravelReviewCard(
                    review = review,
                    navController = navController,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp, horizontal = 12.dp),
                    onEditClick = if (review.creatorId == loggedUser!!.id) {
                        { navController.navigate("editTravelReview/${review.id}/${review.travelProposalId}") }
                    } else null,
                    onImageClick = {images, index ->
                       /*selectedImages.value = images
                        selectedImageIndex.intValue = index
                        showFullScreen.value = true*/
                    },
                    onDeleteClick =  if (review.creatorId == loggedUser!!.id){{

                        scope.launch {
                            TravelReviewsRepository().delete(review.id, onSuccess ={
                                rs.value = rs.value.toList().filter { it.id != review.id }

                            },
                                onFailure = {})
                        }


                    }
                    }else null
                )
            }
        }
    }
}
