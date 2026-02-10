package com.example.travelapp3.ui
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.example.travelapp3.model.TravelProposal
import com.example.travelapp3.repository.TravelProposalRepository
import com.example.travelapp3.viewModel.ProposalListViewModel
import com.example.travelapp3.viewModel.TravelProposalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTravelProposalView(
    proposal: TravelProposal,
    proposalListViewModel: ProposalListViewModel,
    navController: NavHostController
) {
    val viewModel = TravelProposalViewModel(proposal)
    val context = LocalContext.current

    Scaffold (
        topBar = {
            EditAppBar(
                title = "Edit Proposal",
                navController = navController,
                showBackButton = true,
                onNotificationClick = { navController.navigate("notifications") },
            )
        }
    ){ innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            TravelProposalFormView(
                viewModel = viewModel,
                allProposals = proposalListViewModel.proposals.collectAsState().value,
                onSave = { selectedTypes ->
                    val updatedProposal = proposal.copy(
                        title = viewModel.title.value,
                        description = viewModel.description.value,
                        location = viewModel.location.value,
                        price = viewModel.price.value,
                        groupSize = viewModel.groupSize.value,
                        startDate = viewModel.startDate.value,
                        endDate = viewModel.endDate.value,
                        imagePath = viewModel.imagePath.value,
                        eventType = selectedTypes,
                        itinerary = viewModel.itinerary.value,
                        activities = viewModel.activities.value
                    )

                    proposalListViewModel.updateProposal(context, updatedProposal)
                    TravelProposalRepository.updateProposal(updatedProposal, onSuccess = {}, onFailure = {e-> println(e)})
                    navController.popBackStack()
                },
                onCancel = {
                    navController.popBackStack()
                }
            )
        }
    }
}