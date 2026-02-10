package com.example.travelapp3

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.travelapp3.data.notifications
import com.example.travelapp3.model.TravelProposal
import com.example.travelapp3.model.User
import com.example.travelapp3.model.UserReview
import com.example.travelapp3.repository.TravelProposalRepository
import com.example.travelapp3.repository.UserReviewsRepository
import com.example.travelapp3.ui.ChatView
import com.example.travelapp3.ui.AddTravelReviewView
import com.example.travelapp3.ui.AddUserReviewView
import com.example.travelapp3.ui.ChatInfoScreen
import com.example.travelapp3.ui.CreateTravelProposalView
import com.example.travelapp3.ui.EditProfileScreen
import com.example.travelapp3.ui.ProfileSetting
import com.example.travelapp3.ui.EditTravelProposalView
import com.example.travelapp3.ui.GroupChatListView
import com.example.travelapp3.ui.ForgotPasswordScreen
import com.example.travelapp3.ui.HomeScreen
import com.example.travelapp3.ui.LoginScreen
import com.example.travelapp3.ui.ManageParticipantsRequestsView
import com.example.travelapp3.ui.Notifications
import com.example.travelapp3.ui.ProfileScreen
import com.example.travelapp3.ui.RegisterScreen
import com.example.travelapp3.ui.ShowTravelProposalDetails
import com.example.travelapp3.ui.TravelProposalListOtherView
import com.example.travelapp3.ui.TravelProposalListOwnView
import com.example.travelapp3.ui.WelcomeScreen
import com.example.travelapp3.viewModel.LoginViewModel
import com.example.travelapp3.viewModel.ProposalListViewModel
import com.example.travelapp3.viewModel.TravelProposalViewModel
import com.example.travelapp3.viewModel.UserViewModel
import com.example.travelapp3.viewModel.loggedUser
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val listViewModel: ProposalListViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel()
    val context = LocalContext.current
    val currentUser = Firebase.auth.currentUser

    var isAppInitialized by remember { mutableStateOf(currentUser == null) }
    var startDestination by remember { mutableStateOf("welcome") }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            userViewModel.init(context)

            if (loggedUser != null) {
                listViewModel.loadProposals(context)
                startDestination = "home/0"
            } else {
            Firebase.auth.signOut()
            startDestination = "welcome"
            }
        }
        isAppInitialized = true
    }

    if (!isAppInitialized) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(
        route = "navGraph",
        navController = navController, startDestination = startDestination) {

        composable("welcome") {
            WelcomeScreen(navController)
        }

        composable(
            route = "login",
            deepLinks = listOf(navDeepLink { uriPattern = "travelapp://login/" })
        ) {
            val loginViewModel: LoginViewModel = viewModel()
            LoginScreen(loginViewModel, navController)
        }

        composable("register") {
            val loginViewModel: LoginViewModel = viewModel()
            RegisterScreen(loginViewModel, navController)
        }

        composable(
            route = "home/{tabIndex}",
            deepLinks = listOf(navDeepLink { uriPattern = "travelapp://home/{tabIndex}" })
        ) {
            val proposalViewModel: ProposalListViewModel = viewModel()
            val tabIndex = it.arguments?.getString("tabIndex")?.toIntOrNull() ?: 0

            HomeScreen(navController, proposalViewModel, viewModel = userViewModel, tabIndex = tabIndex)
        }

        composable(
            route = "travelProposalDetails/{proposalId}",
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "travelapp://proposals/{proposalId}"
                }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("proposalId")
            val proposalState = remember { mutableStateOf<TravelProposal?>(null) }
            val loading = remember { mutableStateOf(true) }
            val error = remember { mutableStateOf<String?>(null) }

            LaunchedEffect(id) {
                if (id != null) {
                    TravelProposalRepository.fetchProposalById(
                        proposalId = id,
                        onSuccess = {


                            proposalState.value = it
                            loading.value = false
                        },
                        onFailure = {
                            error.value = it.message
                            loading.value = false
                        }
                    )
                } else {
                    error.value = "Invalid ID"
                    loading.value = false
                }
            }

            when {
                loading.value -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                error.value != null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Error: ${error.value}")
                    }
                }

                proposalState.value != null -> {
                    val viewModel = TravelProposalViewModel(proposalState.value!!)
                    val proposalListViewModel: ProposalListViewModel = viewModel()
                    ShowTravelProposalDetails(
                        navHostController = navController,
                        proposal = proposalState.value!!,
                        proposalViewModel = viewModel,
                        proposalListViewModel = proposalListViewModel
                    )
                }

                else -> {
                    Text("Proposal not found")
                }
            }
        }

        composable(
            route = "travelProposalList/own",
            deepLinks = listOf(navDeepLink { uriPattern = "travelapp://proposals/own" })
        ) {
            val userId = it.arguments?.getString("userId")
            val userState = remember { mutableStateOf<User?>(null) }

            LaunchedEffect(userId) {
                if (userId != null) {
                    userState.value = userViewModel.getUserById(userId)
                }
            }

            userState.value?.let { user ->
                TravelProposalListOwnView(
                    navController = navController,
                    proposalListViewModel = ProposalListViewModel(),
                    profile = user
                )
            } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        composable(
            route = "profileView/{userId}",
            deepLinks = listOf(navDeepLink { uriPattern = "travelapp://profiles/{userId}" })
        ) {
            val userId = it.arguments?.getString("userId")
            val userState = remember { mutableStateOf<User?>(null) }
            val proposalViewModel: ProposalListViewModel = viewModel()

            LaunchedEffect(userId) {
                if (userId != null) {
                    userState.value = userViewModel.getUserById(userId)
                }
            }

            userState.value?.let { user ->
                ProfileScreen(
                    profile = user,
                    navHostController = navController,
                    proposalViewModel = proposalViewModel,
                    showTopBar = true
                )
            } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        composable(
            route = "travelProposalList/other",
            deepLinks = listOf(navDeepLink { uriPattern = "travelapp://proposals/other" })
        ) {
            TravelProposalListOtherView(
                proposalViewModel = listViewModel,
                navController = navController
            )
        }

        composable(
            route = "forgot-password",
        ) {
            val loginViewModel: LoginViewModel = viewModel()
            ForgotPasswordScreen(
              viewModel = loginViewModel,
                navHostController = navController

            )
        }

        composable(
            route = "createTravelProposal",
            deepLinks = listOf(navDeepLink { uriPattern = "travelapp://proposals/create" })
        ) {
            CreateTravelProposalView(
                proposalListViewModel = listViewModel,
                navController = navController
            )
        }

        composable(
            route = "editTravelProposal/{proposalId}",
            deepLinks = listOf(navDeepLink { uriPattern = "travelapp://proposals/{proposalId}/edit" })
        ) { backStackEntry ->

            val id = backStackEntry.arguments?.getString("proposalId")

            if (id == null) {
                Text("Invalid proposal ID")
                return@composable
            }

            val proposalResult = produceState<Result<TravelProposal>?>(initialValue = null, id) {
                val deferred = kotlinx.coroutines.CompletableDeferred<Result<TravelProposal>>()

                TravelProposalRepository.fetchProposalById(
                    proposalId = id,
                    onSuccess = { proposal ->
                        deferred.complete(Result.success(proposal))
                    },
                    onFailure = { exception ->
                        deferred.complete(Result.failure(exception))
                    }
                )

                value = deferred.await()
            }

            val result = proposalResult.value
            when  {
              result ==   null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

               result.isFailure -> {
                    Text("Error: ${result.exceptionOrNull()?.message}")
                }

               result.isSuccess -> {
                    val proposal = result.getOrNull()
                    if (proposal != null && proposal.creatorId == loggedUser!!.id) {
                        EditTravelProposalView(
                            proposal = proposal,
                            proposalListViewModel = listViewModel,
                            navController = navController
                        )
                    } else {
                        Text("Proposal not found or not owned by you")
                    }
                }
            }
        }

        composable(
            route = "manageParticipantsRequests/{proposalId}",
            deepLinks = listOf(navDeepLink { uriPattern = "travelapp://proposals/{proposalId}/manageRequests" })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("proposalId") ?: ""

            var proposal by remember { mutableStateOf<TravelProposal?>(null) }
            var isLoading by remember { mutableStateOf(true) }
            var error by remember { mutableStateOf<Exception?>(null) }

            LaunchedEffect(id) {
                TravelProposalRepository.fetchProposalById(
                    proposalId = id,
                    onSuccess = {
                        proposal = it
                        isLoading = false
                    },
                    onFailure = {
                        error = it
                        isLoading = false
                    }
                )
            }

            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.fillMaxSize())
                }

                error != null -> {
                    Text("Errore nel caricamento della proposta", color = Color.Red)
                }

                proposal != null -> {
                    ManageParticipantsRequestsView(
                        proposalViewModel = TravelProposalViewModel(proposal!!),
                        navController = navController,
                        ownerView = proposal!!.creatorId == loggedUser!!.id
                    )
                }

                else -> {
                    Text("Proposal not found")
                }
            }
        }


        composable(
            route = "edit_profile",
            deepLinks = listOf(navDeepLink { uriPattern = "travelapp://edit_profile/" })
        ) {
            EditProfileScreen(
                viewModel = userViewModel,
                profile = loggedUser!!,
                navHostController = navController
            )
        }

        composable(
            route = "groupChats",
            deepLinks = listOf(navDeepLink { uriPattern = "travelapp://chats/group" })
        ) {
            GroupChatListView(navController = navController, userId = loggedUser!!.id)
        }



        composable("chat/{chatId}") { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: return@composable
            ChatView(chatId = chatId, userId = loggedUser!!.id, navController = navController)
        }

        composable("chatInfo/{chatId}") { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: return@composable
            ChatInfoScreen(chatId = chatId, navController = navController)
        }

        composable(
            route = "addTravelReview/{proposalId}",
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "travelapp://proposals/{proposalId}/addReview"
                }
            )
        ) { backStackEntry ->
            val proposalId = backStackEntry.arguments?.getString("proposalId")

            if (proposalId != null) {
                AddTravelReviewView(navController = navController, proposalId = proposalId, reviewId = null
                )
            } else {
                Text("Invalid travel ID")
            }
        }

        composable(
            route = "editTravelReview/{reviewId}/{proposalId}",
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "travelapp://proposals/{proposalId}/ediReview"
                }
            )
        ) { backStackEntry ->
            val reviewId = backStackEntry.arguments?.getString("reviewId")
            val proposalId = backStackEntry.arguments?.getString("proposalId")

            if (reviewId != null) {
                AddTravelReviewView(
                    navController = navController,
                    proposalId = proposalId!!,
                    reviewId = reviewId
                )
            }
        }

        composable(
            route = "addUserReview/{userId}",
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "travelapp://profiles/{userId}/addReview"
                }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")
            if (userId != null) {
                AddUserReviewView(navController = navController, reviewedUserId = userId)
            } else {
                Text("Invalid user ID")
            }
        }

        composable(
            route = "editUserReview/{reviewId}",
        ) { backStackEntry ->
            val reviewId = backStackEntry.arguments?.getString("reviewId")

            var review by remember { mutableStateOf<UserReview?>(null) }
            var isLoaded by remember { mutableStateOf(false) }

            LaunchedEffect(reviewId) {
                if (!isLoaded && reviewId != null) {
                    UserReviewsRepository().getById(
                        reviewId = reviewId,
                        onSuccess = {
                            review = it
                            isLoaded = true
                        },
                        onFailure = {
                            Log.e("EditReview", "Errore nel fetch della review", it)
                            isLoaded = true // comunque finito il tentativo
                        }
                    )
                }
            }

            when {
                !isLoaded -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                review != null -> {
                    AddUserReviewView(
                        navController = navController,
                        reviewedUserId = (review as UserReview).reviewedUserId,
                        existingReview = review
                    )
                }

                else -> {
                    Text("Review not found")
                }
            }
        }



        /*
        composable(
            route = "editUserReview/{reviewId}",
            deepLinks = listOf(
                navDeepLink {
                    uriPattern = "travelapp://profiles/{userId}/editReview"
                }
            )
        ) { backStackEntry ->
            val reviewId = backStackEntry.arguments?.getString("reviewId")?.toIntOrNull()
            val existing = userReviews.find { it.id == reviewId }

            if (existing != null) {
                AddUserReviewView(
                    navController = navController,
                    reviewedUserId = existing.reviewedUser.id,
                    existingReview = existing
                )
            } else {
                Text("Review not found")
            }
        }
        */

        composable(route = "notifications") {
            Notifications(
                navController = navController,
                notifications = notifications
            )
        }

        composable(
            route = "home?tab={tab}",
            arguments = listOf(navArgument("tab") {
                defaultValue = "main"
                type = NavType.StringType
            })
        ) { backStackEntry ->
            val selectedTab = backStackEntry.arguments?.getString("tab") ?: "main"
            val tabIndex = when (selectedTab) {
                "profile" -> 3
                "TravelProposalListOtherView" -> 2
                "TravelProposalListOwnView" -> 1
                else -> 0 // default to "main"
            }

            val proposalViewModel: ProposalListViewModel = viewModel()

            HomeScreen(
                navHostController = navController,
                proposalViewModel = proposalViewModel,
                viewModel = userViewModel,
                tabIndex = tabIndex
            )
        }

        composable(
            route = "setting/{userId}",
            arguments = listOf(navArgument("userId") {
                type = NavType.StringType
            })
        ) {
            val userId = it.arguments?.getString("userId")
            val userState = remember { mutableStateOf<User?>(null) }
            val proposalViewModel: ProposalListViewModel = viewModel()

            LaunchedEffect(userId) {
                if (userId != null) {
                    userState.value = userViewModel.getUserById(userId)
                }
            }

            userState.value?.let { user ->
                ProfileSetting(
                    profile = user,
                    navHostController = navController,
                    showTopBar = true
                )
            } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}
