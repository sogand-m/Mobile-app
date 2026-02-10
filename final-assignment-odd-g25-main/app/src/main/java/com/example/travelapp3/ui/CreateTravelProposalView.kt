package com.example.travelapp3.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.example.travelapp3.data.ProposalStorage
import com.example.travelapp3.model.*
import com.example.travelapp3.repository.ChatRepository
import com.example.travelapp3.model.Continent
import com.example.travelapp3.model.TravelProposal
import com.example.travelapp3.model.User
import com.example.travelapp3.viewModel.ProposalListViewModel
import com.example.travelapp3.viewModel.TravelProposalViewModel
import com.example.travelapp3.viewModel.loggedUser
import com.google.firebase.firestore.FirebaseFirestore
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTravelProposalView(proposalListViewModel: ProposalListViewModel,navController: NavHostController) {
    val placeholderUser = User(
        id = "ciao",
        fullName = "Current User",
        nickname = "user123",
        email = "user@example.com",
        bio = "Travel lover",
        type = "Standard",
        imageURL = "https://example.com/avatar.png"
    )
    val blankProposal = TravelProposal(
        id = "-1",
        title = "",
        description = "",
        eventType = listOf(),
        imagePath = "",
        creatorId = placeholderUser.id,
        location = "",
        continent = Continent.Europe,
        startDate = LocalDate.now(),
        endDate = LocalDate.now().plusDays(1),
        groupSize = 10,
        itinerary = emptyList(),
        activities = emptyList(),
        price = 0.0,
        participants = mutableSetOf(),
        pendingParticipants = mutableSetOf(),
        rejectedParticipants = mutableSetOf()
    )

    val viewModel = TravelProposalViewModel(blankProposal)
    val context = LocalContext.current

    Scaffold(
        topBar = {
            EditAppBar(
                title = "Add New Proposal",
                navController = navController,
                showBackButton = true,
                onNotificationClick = { navController.navigate("notifications") },
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TravelProposalFormView(
                viewModel = viewModel,
                allProposals = proposalListViewModel.proposals.collectAsState().value,
                onSave = { selectedTypes ->
                    val title = viewModel.title.value
                    val description = viewModel.description.value
                    val location = viewModel.location.value
                    val price = viewModel.price.value
                    val groupSize = viewModel.groupSize.value
                    val startDate = viewModel.startDate.value
                    val endDate = viewModel.endDate.value
                    val imagePath = viewModel.imagePath.value
                    val itinerary = viewModel.itinerary.value
                    println("ciao it is $itinerary")
                    val activities = viewModel.activities.value
                    val nextId = FirebaseFirestore.getInstance().collection("travelProposals").document().id
                    val newProposal = TravelProposal(
                        id = nextId,
                        title = title,
                        description = description,
                        location = location,
                        price = price,
                        startDate = startDate,
                        endDate = endDate,
                        imagePath = if(imagePath.isNotBlank()) imagePath else "res://beach",
                        eventType = selectedTypes,
                        continent = Continent.Europe, // placeholder..do we really need the continent?
                        groupSize = groupSize,
                        creatorId = loggedUser!!.id,
                        participants = mutableSetOf(loggedUser!!.id),
                        itinerary = itinerary,
                        activities = activities,
                        pendingParticipants = mutableSetOf(),
                        rejectedParticipants = mutableSetOf()
                    )
                    val chat = Chat(
                        id = nextId,
                        participants = listOf(loggedUser!!.id),
                        name = title
                    )
                    ChatRepository().createChat(chat)


                    proposalListViewModel.addProposal(context, newProposal)
                    val savedProposals = ProposalStorage.load(context)
                    println("SavedProposals:  ${savedProposals.size}")
                    println("Proposal added: $proposalListViewModel")

                    navController.navigate("travelProposalDetails/${newProposal.id}"){
                        popUpTo("createTravelProposal") { inclusive = true }
                    }
                },
                onCancel = {
                    navController.popBackStack()
                }
            )

        }
    }
}