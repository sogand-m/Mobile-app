package com.example.travelapp3.ui


import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import com.example.travelapp3.repository.UserRepository
import com.example.travelapp3.viewModel.ProposalListViewModel
import com.example.travelapp3.viewModel.loggedUser
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun TravelProposalListOtherView(
    proposalViewModel: ProposalListViewModel = viewModel(),
    navController: NavHostController
) {
    val context = LocalContext.current

    var isLoading by remember { mutableStateOf(true) }
    var proposals by remember { mutableStateOf<List<TravelProposal>>(emptyList()) }


    // Carica le proposals all'avvio
    LaunchedEffect(Unit) {
        try {
            proposalViewModel.loadProposals(context)
            proposals = proposalViewModel.proposals.value
        } catch (e: Exception) {
            Log.e("TravelProposalListOtherView", "Errore nel caricamento delle proposte", e)
        } finally {
            isLoading = false
        }
    }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    // UI dei filtri e proposte
    val searchText = remember { mutableStateOf("") }
    val selectedType = remember { mutableStateOf(setOf<TravelProposalType>()) }
    val minPrice = remember { mutableFloatStateOf(0f) }
    val maxPrice = remember { mutableFloatStateOf(10000f) }
    val priceRange = remember { mutableStateOf(0f..10000f) }
    val selectedContinents = remember { mutableStateOf(setOf<Continent>()) }
    val durationRange = remember { mutableStateOf(1f..30f) }
    val groupSize = remember { mutableStateOf(5..100) }

    val filteredProposals = proposals.filter { proposal ->
        val duration = ChronoUnit.DAYS.between(proposal.startDate, proposal.endDate).toFloat()
        val isFutureProposal = proposal.endDate.isAfter(LocalDate.now())

        (selectedType.value.isEmpty() || proposal.eventType.any { it in selectedType.value }) &&
                (selectedContinents.value.isEmpty() || selectedContinents.value.contains(proposal.continent)) &&
                proposal.title.contains(searchText.value, ignoreCase = true) &&
                proposal.price in priceRange.value &&
                (duration in durationRange.value) &&
                proposal.groupSize in groupSize.value &&
                isFutureProposal
    }

    val currentUserType = loggedUser!!.type
    val personalizedProposals = filteredProposals.filter {
        when (currentUserType) {
            "Relaxation Seeker" -> TravelProposalType.Relax in it.eventType
            "Adventure" -> TravelProposalType.Adventure in it.eventType
            "Culture Lover" -> TravelProposalType.Explore in it.eventType
            else -> false
        }
    }


    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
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
            }

            //Spacer(modifier = Modifier.height(8.dp))

          

            // Spacer(modifier = Modifier.height(10.dp))


            item {
                Text(
                    text = "For You",
                    color = Color.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(personalizedProposals) { proposal ->
                        TravelProposalForYouCard(
                            proposal = proposal,
                            onClick = {
                                navController.navigate("travelProposalDetails/${proposal.id}")
                            }
                        )
                    }
                }
            }

            //Spacer(modifier = Modifier.height(30.dp))

            item {
                Text(
                    text = "Travel Packages",
                    color = Color.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            items(filteredProposals.chunked(2)) { rowItems ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { proposal ->
                        TravelProposalCard(
                            proposal = proposal,
                            proposalViewModel = proposalViewModel,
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
fun TravelProposalCard(
    proposal: TravelProposal,
    proposalViewModel: ProposalListViewModel = viewModel(),
    onClick: () -> Unit
) {
    val title = proposal.title
    val creatorId = proposal.creatorId
    val startDate = proposal.startDate
    val endDate = proposal.endDate
    val price = proposal.price
    val imagePath = proposal.imagePath

    val dateFormatter = DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH)
    val coroutineScope = rememberCoroutineScope();
    val creator = proposalViewModel.creators[proposal.creatorId]

    val isSaved =  remember{mutableStateOf(loggedUser!!.wishList.contains(proposal.id))}

    LaunchedEffect(proposal.creatorId) {
        if (creator == null) {
            proposalViewModel.loadCreator(proposal.creatorId)
        }
    }


    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(8.dp)
                .height(300.dp)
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

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .padding(6.dp)
                        .clickable {
                            if (isSaved.value) {
                                loggedUser!!.wishList.remove(proposal.id)
                                isSaved.value = false
                            } else {
                                loggedUser!!.wishList.add(proposal.id)
                                isSaved.value = true
                            }
                            coroutineScope.launch {
                                UserRepository.updateUser(loggedUser!!)
                            }
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(25.dp)
                            .background(Color.White, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ){
                        Icon(
                            imageVector = if (isSaved.value) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            tint = Color.Red,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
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

                    Spacer(modifier = Modifier.height(10.dp))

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

@Composable
fun TravelProposalForYouCard(
    proposal: TravelProposal,
    proposalViewModel: ProposalListViewModel = viewModel(),
    onClick: () -> Unit
) {
    val dateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
    val imageUrl = proposal.imagePath
    val isSaved =  remember{mutableStateOf(loggedUser!!.wishList.contains(proposal.id))}

    val coroutineScope = rememberCoroutineScope()


    Box(
        modifier = Modifier
            .width(300.dp)
            .height(200.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        // Background image
        AsyncImage(
            model = imageUrl,
            contentDescription = "Travel Image",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f))
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .padding(6.dp)
                .clickable {
                    if (isSaved.value) {
                        loggedUser!!.wishList.remove(proposal.id)
                        isSaved.value = false
                    } else {
                        loggedUser!!.wishList.add(proposal.id)
                        isSaved.value = true
                    }
                    coroutineScope.launch {
                        UserRepository.updateUser(loggedUser!!)
                    }

                }
        ) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(25.dp)
                    .background(Color.White, shape = CircleShape),
                contentAlignment = Alignment.Center
            ){
                Icon(
                    imageVector = if (isSaved.value) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    tint = Color.Red,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        Column (
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 4.dp)
                .width(280.dp)
                .height(85.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = proposal.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            Modifier.size(15.dp),
                            tint = Color.White
                        )

                        Text(
                            proposal.location,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            color = Color.White,
                            modifier = Modifier.padding(start = 3.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.CalendarToday,
                                contentDescription = null,
                                Modifier.size(15.dp),
                                tint = Color.White
                            )
                            Text(
                                "${proposal.startDate.format(dateFormatter)} - ${
                                    proposal.endDate.format(
                                        dateFormatter
                                    )
                                }",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(start = 3.dp)
                            )
                        }

                        Text(
                            text = "€${proposal.price}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelProposalSearchBarWithFilter(
    searchText: MutableState<String>,
    selectedType: MutableState<Set<TravelProposalType>>,
    selectedContinents: MutableState<Set<Continent>>,
    priceRange: MutableState<ClosedFloatingPointRange<Float>>,
    minPrice: MutableState<Float>,
    maxPrice: MutableState<Float>,
    durationRange: MutableState<ClosedFloatingPointRange<Float>>,
    groupSize: MutableState<IntRange>
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val showSheet = remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchText.value,
                onValueChange = { searchText.value = it },
                label = { Text("Search...", color = Color(0xFF496E5B)) },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color(0xFF496E5B)
                    )
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(50.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFD7E4DD),
                    unfocusedBorderColor = Color(0xFFD7E4DD),
                    cursorColor = Color(0xFFD7E4DD)
                )
            )

            IconButton(onClick = { showSheet.value = true }) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Filter",
                    tint = Color(0xFF496E5B)
                )
            }
        }

        if (showSheet.value) {
            ModalBottomSheet(
                onDismissRequest = { showSheet.value = false },
                sheetState = sheetState,
                containerColor = Color.White
            ) {
                TravelProposalFilterSheet(
                    selectedType = selectedType,
                    selectedContinents = selectedContinents,
                    priceRange = priceRange,
                    minPrice = minPrice,
                    maxPrice = maxPrice,
                    durationRange = durationRange,
                    groupSize = groupSize,
                    onDismiss = { showSheet.value = false }
                )
            }
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TravelProposalFilterSheet(
    selectedType: MutableState<Set<TravelProposalType>>,
    selectedContinents: MutableState<Set<Continent>>,
    priceRange: MutableState<ClosedFloatingPointRange<Float>>,
    minPrice: MutableState<Float>,
    maxPrice: MutableState<Float>,
    durationRange: MutableState<ClosedFloatingPointRange<Float>>,
    groupSize: MutableState<IntRange>,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Filters",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color(0xFF496E5B)
                )
            }

            // Categories
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                "Categories",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF496E5B)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    label = { Text("Relax") },
                    selected = TravelProposalType.Relax in selectedType.value,
                    onClick = {
                        selectedType.value = selectedType.value.toMutableSet().apply {
                            if (contains(TravelProposalType.Relax)) remove(TravelProposalType.Relax)
                            else add(TravelProposalType.Relax)
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF496E5B),
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    label = { Text("Adventure") },
                    selected = TravelProposalType.Adventure in selectedType.value,
                    onClick = {
                        selectedType.value = selectedType.value.toMutableSet().apply {
                            if (contains(TravelProposalType.Adventure)) remove(TravelProposalType.Adventure)
                            else add(TravelProposalType.Adventure)
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF496E5B),
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    label = { Text("Explore") },
                    selected = TravelProposalType.Explore in selectedType.value,
                    onClick = {
                        selectedType.value = selectedType.value.toMutableSet().apply {
                            if (contains(TravelProposalType.Explore)) remove(TravelProposalType.Explore)
                            else add(TravelProposalType.Explore)
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF496E5B),
                        selectedLabelColor = Color.White
                    )
                )
            }

            // Continent
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                "Continent",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF496E5B)
            )

            val continents = Continent.entries

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                continents.forEach { continent ->
                    FilterChip(
                        label = { Text(continent.name) },
                        selected = continent in selectedContinents.value,
                        onClick = {
                            selectedContinents.value =
                                selectedContinents.value.toMutableSet().apply {
                                    if (contains(continent)) remove(continent) else add(continent)
                                }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF496E5B),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Price range
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                "Price",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF496E5B)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("€${priceRange.value.start.toInt()}")
                Text("€${priceRange.value.endInclusive.toInt()}")
            }

            RangeSlider(
                value = priceRange.value,
                onValueChange = { priceRange.value = it },
                valueRange = minPrice.value..maxPrice.value,
                steps = 10,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp),
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF496E5B),
                    activeTrackColor = Color(0xFF496E5B),
                    inactiveTrackColor = Color(0xFF496E5B)
                )
            )

            // Duration range
            Spacer(modifier = Modifier.height(20.dp))
            Text("Duration", style = MaterialTheme.typography.bodyMedium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${durationRange.value.start.toInt()} days")
                Text("${durationRange.value.endInclusive.toInt()} days")
            }

            RangeSlider(
                value = durationRange.value,
                onValueChange = { durationRange.value = it },
                valueRange = 1f..30f,
                steps = 10,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp),
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF496E5B),
                    activeTrackColor = Color(0xFF496E5B),
                    inactiveTrackColor = Color(0xFF496E5B)
                )
            )


            // Group size
            Spacer(modifier = Modifier.height(20.dp))
            Text("Group size", style = MaterialTheme.typography.bodyMedium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${groupSize.value.first}")
                Text("${groupSize.value.last}")
            }

            val floatRange: ClosedFloatingPointRange<Float> =
                groupSize.value.first.toFloat()..groupSize.value.last.toFloat()

            RangeSlider(
                value = floatRange,
                onValueChange = {
                    val intStart = it.start.roundToInt()
                    val intEnd = it.endInclusive.roundToInt()
                    groupSize.value = intStart..intEnd
                },
                valueRange = 5f..100f,
                steps = 10,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp),
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF496E5B),
                    activeTrackColor = Color(0xFF496E5B),
                    inactiveTrackColor = Color(0xFF496E5B)
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        selectedType.value = emptySet()
                        priceRange.value = minPrice.value..maxPrice.value
                        selectedContinents.value = emptySet()
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF496E5B))
                ) {
                    Text("Reset Filters", color = Color.White)
                }

                Button(
                    onClick = {
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF496E5B))
                ) {
                    Text("Save", color = Color.White)
                }
            }
        }
    }
}