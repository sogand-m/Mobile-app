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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.travelapp3.model.User
import com.example.travelapp3.repository.UserRepository
import com.example.travelapp3.viewModel.TravelProposalViewModel
import com.example.travelapp3.viewModel.UserViewModel
import com.example.travelapp3.viewModel.loggedUser

@Composable
fun ManageParticipantsRequestsView(proposalViewModel: TravelProposalViewModel, navController: NavHostController, ownerView: Boolean) {
    var selectedOptionIndex =  remember { mutableIntStateOf(0) }
    Scaffold (
        content = { innerPadding ->  Column(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            )
            {
                LazyRow(

                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  item {
                      Button(
                          onClick = {
                              selectedOptionIndex.intValue = 0
                          },
                          colors = ButtonDefaults.buttonColors(
                              if (selectedOptionIndex.intValue == 0)
                                  Color(0xFF496E5B)
                              else
                                  Color.Gray
                          )
                      ) {
                          Text("Participants accepted")
                      }
                  }
                  item {
                      Button(
                          onClick = {
                              selectedOptionIndex.intValue = 1
                          },
                          colors = ButtonDefaults.buttonColors(
                              if (selectedOptionIndex.intValue == 1)
                                  Color(0xFF496E5B) else
                                  Color.Gray
                          )
                      ) {
                          Text("Participants requests")
                      }
                  }
                  item {
                      Button(
                          onClick = {
                              selectedOptionIndex.intValue = 2
                          },
                          colors = ButtonDefaults.buttonColors(
                              if (selectedOptionIndex.intValue == 2)
                                  Color(0xFF496E5B) else
                                  Color.Gray
                          )
                      ) {
                          Text("Participants rejected")
                      }
                  }
              }

                if (selectedOptionIndex.intValue == 0)
                    buildParticipantsAcceptedView(proposalViewModel, navController)
                else if(selectedOptionIndex.intValue == 1)
                    buildParticipantsRequestsView(proposalViewModel, navController)
                else
                    buildParticipantsRejectedView(proposalViewModel, navController)

            }

        }

        }
    )
}

@Composable
fun UserParticipantCard(userId: String, action: @Composable (User) -> Unit, navController: NavHostController) {
    var user by remember { mutableStateOf<User?>(null) }

    LaunchedEffect(userId) {
        user = UserRepository.getUserById(userId).getOrNull();
    }

    if (user != null) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .clickable {
                    navController.navigate("profileView/${user!!.id}")
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = user!!.imageURL,
                    contentDescription = "User image",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = user!!.fullName,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            action(user!!)
        }
    }
}


@Composable
fun buildParticipantsAcceptedView(proposalViewModel: TravelProposalViewModel, navController: NavHostController) {
    val users = proposalViewModel.participants.collectAsState().value
    LazyColumn {
        items(users.toList()) { userId ->
           /*TODO: reviews
            val alreadyReviewed = remember {
                userReviews.any{it.creator.id == loggedUser!!.id && it.reviewedUser.id == user.id }
            }*/
            val alreadyReviewed = false;

            UserParticipantCard(
                userId = userId,

                action = {
                    if(userId != loggedUser!!.id && !alreadyReviewed){
                        Button(
                            onClick = {
                                navController.navigate("addUserReview/${userId}")
                            },
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF496E5B),
                                contentColor = Color.White
                            ),
                        ) {
                            Text("Add Review")
                        }
                    }
                    Box(
                        modifier = Modifier.padding(end = 16.dp),
                    )
                },
               navController

            )
        }
    }
}

@Composable
fun buildParticipantsRejectedView(proposalViewModel: TravelProposalViewModel, navController: NavHostController){
    val users = proposalViewModel.rejectedParticipants.collectAsState().value
    LazyColumn {
        items(users.toList()) { userId ->
            UserParticipantCard(
                userId = userId,
                action = {
                    Box(
                        modifier = Modifier.padding(end = 16.dp),
                    )
                },
                navController
            )
        }
    }
}



@Composable
fun buildParticipantsRequestsView(proposalViewModel: TravelProposalViewModel, navController: NavHostController){
    val users = proposalViewModel.pendingParticipants.collectAsState().value
    LazyColumn {
        items(users.toList()) { userId ->
            UserParticipantCard(
                userId = userId,
                action = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton (
                            onClick = {
                                proposalViewModel.rejectUser(userId)
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color.Red.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Reject",
                                tint = Color.Red
                            )
                        }

                        IconButton(
                            onClick = {
                                proposalViewModel.acceptUser(userId)
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFF496E5B).copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Accept",
                                tint = Color(0xFF496E5B)
                            )
                        }
                    }
                },
                navController

            )
        }
    }
}