package com.example.travelapp3.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.travelapp3.model.Continent
import com.example.travelapp3.model.TravelProposal
import com.example.travelapp3.model.TravelProposalType
import com.example.travelapp3.viewModel.ProposalListViewModel
import java.time.temporal.ChronoUnit
import com.example.travelapp3.model.User
import com.example.travelapp3.viewModel.loggedUser
import java.time.format.DateTimeFormatter
import java.util.Locale


@Composable
fun WishListScreen (
    navController: NavHostController,
    proposalListViewModel: ProposalListViewModel,
    profile: User
) {
    val proposals = proposalListViewModel.proposals.collectAsState().value
    val searchText = remember { mutableStateOf("") }
    val selectedType = remember { mutableStateOf(setOf<TravelProposalType>()) }
    val minPrice = remember { mutableFloatStateOf(0f) }
    val maxPrice = remember { mutableFloatStateOf(10000f) }
    val priceRange = remember { mutableStateOf(0f..10000f) }
    val selectedContinents = remember { mutableStateOf(setOf<Continent>()) }
    val durationRange = remember { mutableStateOf(1f..30f) }
    val groupSize = remember { mutableStateOf(5..100) }
    println("ciao di nuovo ${proposals.size}")
    val wishlistIds = loggedUser!!.wishList
    val wishlistProposals = proposals
        .filter { it.id in wishlistIds }
        .filter { proposal ->
            val duration = ChronoUnit.DAYS.between(proposal.startDate, proposal.endDate).toFloat()

            (selectedType.value.isEmpty() || proposal.eventType.any { it in selectedType.value }) &&
                    (selectedContinents.value.isEmpty() || selectedContinents.value.contains(proposal.continent)) &&
                    proposal.title.contains(searchText.value, ignoreCase = true) &&
                    proposal.price in priceRange.value &&
                    duration in durationRange.value &&
                    proposal.groupSize in groupSize.value
        }



    Scaffold{ innerPadding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .background(Color.White)){
            TravelProposalSearchBarWithFilter(
                searchText = searchText,
                selectedType = selectedType,
                selectedContinents = selectedContinents,
                priceRange = priceRange,
                minPrice = minPrice,
                maxPrice = maxPrice,
                durationRange = durationRange,
                groupSize = groupSize
            )

            if (wishlistProposals.isEmpty()) {
                Text(
                    "You haven’t saved any proposals yet.",
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(vertical = 30.dp)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(8.dp)
                ) {
                    items(wishlistProposals) { proposal ->
                        TravelWishListCard (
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
}


@Composable
fun TravelWishListCard(
    proposal: TravelProposal,
    proposalViewModel: ProposalListViewModel = viewModel(),
    onClick: () -> Unit
) {
    val title = proposal.title
    val creatorId = proposal.creatorId;
    val startDate = proposal.startDate
    val endDate = proposal.endDate
    val price = proposal.price
    val context = LocalContext.current
    val imagePath = proposal.imagePath

    val dateFormatter = DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH)

    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val isLargeScreen = screenWidth > 360

    val creator = proposalViewModel.creators[proposal.creatorId]

    LaunchedEffect(proposal.creatorId) {
        if (creator == null) {
            proposalViewModel.loadCreator(proposal.creatorId)
        }
    }


    Box(
        modifier = Modifier
            .fillMaxWidth(1f),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(8.dp)
                .height(200.dp)
                .clickable { onClick() }
                .clip(RoundedCornerShape(20.dp)),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                AsyncImage(
                    model = imagePath,
                    contentDescription = "Proposal image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${startDate.format(dateFormatter)} - ${endDate.format(dateFormatter)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "€$price",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White
                        )

                        if (creator?.imageURL != null) {
                            AsyncImage(
                                model = creator.imageURL,
                                contentDescription = "Creator image",
                                modifier = Modifier
                                    .size(35.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, Color.White, CircleShape)
                            )
                        }
                    }

                }
            }
        }
    }
}