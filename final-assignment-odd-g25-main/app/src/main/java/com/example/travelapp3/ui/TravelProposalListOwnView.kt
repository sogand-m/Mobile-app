package com.example.travelapp3.ui


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.example.travelapp3.model.Continent
import com.example.travelapp3.model.TravelProposal
import com.example.travelapp3.model.TravelProposalType
import com.example.travelapp3.model.User
import com.example.travelapp3.viewModel.ProposalListViewModel
import com.example.travelapp3.viewModel.loggedUser
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale


@Composable
fun TravelProposalListOwnView (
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
    val ownProposals = proposals
        .filter { it.creatorId == profile.id }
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

                if (ownProposals.isEmpty()) {
                    Text(
                        "You haven’t created any proposals yet.",
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(vertical = 30.dp)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        items(ownProposals) { proposal ->
                            TravelOwnProposalCard(
                                proposal = proposal,
                                onClick = {
                                    navController.navigate("travelProposalDetails/${proposal.id}")
                                }
                            )
                        }
                    }
                }
        }
        AddNewProposal(profile = profile, navController)
    }
}

@Composable
fun TravelOwnProposalCard(
    proposal: TravelProposal,
    onClick: () -> Unit
) {
    val dateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
    val imageUrl = proposal.imagePath

    Box(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(1f)
            .height(200.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = "Travel Image",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.2f))
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = proposal.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    Modifier.size(12.dp),
                    tint = Color.White
                )

                Spacer(Modifier.width(4.dp))

                Text(
                    proposal.location,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    maxLines = 1
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.CalendarToday,
                    contentDescription = null,
                    Modifier.size(12.dp),
                    tint = Color.White
                )

                Spacer(Modifier.width(4.dp))

                Text(
                    "${proposal.startDate.format(dateFormatter)} - ${proposal.endDate.format(dateFormatter)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
        }
    }
}


@Composable
fun TravelPastProposalCard(
    proposal: TravelProposal,
    onClick: () -> Unit
) {
    val title = proposal.title
    val creator = proposal.creatorId
    val startDate = proposal.startDate
    val endDate = proposal.endDate
    val price = proposal.price
    val context = LocalContext.current
    val imagePath = proposal.imagePath

    val dateFormatter = DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(8.dp)
                .width(283.dp)
                .height(125.dp)
                .clickable { onClick() },
            elevation = CardDefaults.cardElevation(4.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF496E5B)
            )
        ) {
            Row(
                modifier = Modifier
                    .padding(top = 6.dp, start = 12.dp)
                    .fillMaxWidth()
                    .height(115.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                AsyncImage(
                    model = imagePath,
                    contentDescription = "Proposal image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(115.dp)
                        .height(100.dp)
                        .clip(RoundedCornerShape(8.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column (
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "${startDate.format(dateFormatter)} - ${endDate.format(dateFormatter)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )

                    Text(
                        text = "€$price",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            }
        }
    }
}


@Composable
fun AddNewProposal(
    profile: User,
    navController: NavHostController)
{
    if (profile.id == loggedUser!!.id) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 8.dp, bottom = 8.dp)
        ) {
            FloatingActionButton(
                onClick = {
                    navController.navigate("createTravelProposal")
                },
                modifier = Modifier
                    .size(70.dp)
                    .align(Alignment.BottomEnd),
                shape = CircleShape,
                containerColor = Color(0x9965B891),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add new proposal",
                    tint = Color(0xFF00241B),
                    modifier = Modifier.size(25.dp)

                )
            }
        }
    }
}