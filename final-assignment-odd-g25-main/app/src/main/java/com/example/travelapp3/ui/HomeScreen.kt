package com.example.travelapp3.ui


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.travelapp3.viewModel.ProposalListViewModel
import com.example.travelapp3.viewModel.UserViewModel
import com.example.travelapp3.viewModel.loggedUser
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navHostController: NavHostController,
    proposalViewModel: ProposalListViewModel,
    viewModel: UserViewModel,
    tabIndex: Int = 0
) {
    val selectedIndex = rememberSaveable {
        mutableIntStateOf(tabIndex)
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()


    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(250.dp)
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {

                Spacer(Modifier.height(35.dp))

                AsyncImage(
                    model = loggedUser?.imageURL,
                    contentDescription = "Profile Image",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(Modifier.height(25.dp))

                Text(
                    "My Profile",
                    modifier = Modifier.clickable {
                        navHostController.navigate("home?tab=profile")
                        scope.launch {
                            drawerState.close()
                        }
                    })

                Spacer(Modifier.height(25.dp))

                Text(
                    "Chats",
                    modifier = Modifier.clickable {
                        navHostController.navigate("groupChats")
                        scope.launch {
                            drawerState.close()
                        }
                    })

                Spacer(Modifier.height(25.dp))

                Text(
                    "Settings",
                    modifier = Modifier.clickable {
                        navHostController.navigate("edit_profile")
                        scope.launch {
                            drawerState.close()
                        }
                    })

                //Spacer(Modifier.height(25.dp))

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 40.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    LogoutButton(navController = navHostController)
                }
            }
        },
        content = {
            Scaffold(
                topBar = {
                    TopAppBar(
                        profileImageUrl = loggedUser?.imageURL,
                        nickname = loggedUser?.nickname,
                        navHostController = navHostController,
                        showWelcome = selectedIndex.intValue != 3,
                        onNotificationClick = { navHostController.navigate("notifications") },
                        onSettingsClick = {
                            if (selectedIndex.intValue == 3) {
                                navHostController.navigate("edit_profile")
                            }
                        },
                        onProfileImageClick = {
                            scope.launch { drawerState.open() }
                        }
                    )
                },

                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = selectedIndex.intValue == 0,
                            onClick = { selectedIndex.intValue = 0 },
                            icon = { Icon(Icons.Default.Map, contentDescription = "Explore") },
                            label = { Text("Explore") }
                        )
                        NavigationBarItem(
                            selected = selectedIndex.intValue == 1,
                            onClick = { selectedIndex.intValue = 1 },
                            icon = {
                                Icon(
                                    Icons.Default.Explore,
                                    contentDescription = "My proposals"
                                )
                            },
                            label = { Text("My Proposals") }
                        )
                        NavigationBarItem(
                            selected = selectedIndex.intValue == 2,
                            onClick = { selectedIndex.intValue = 2 },
                            icon = {
                                Icon(
                                    Icons.Default.FavoriteBorder,
                                    contentDescription = "Wishlist"
                                )
                            },
                            label = { Text("Wishlist") }
                        )
                        NavigationBarItem(
                            selected = selectedIndex.intValue == 3,
                            onClick = { selectedIndex.intValue = 3 },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                            label = { Text("Profile") }
                        )
                    }
                }) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (selectedIndex.intValue) {
                        0 -> TravelProposalListOtherView(
                            proposalViewModel = proposalViewModel,
                            navController = navHostController
                        )

                        1 -> TravelProposalListOwnView(
                            navHostController,
                            proposalListViewModel = proposalViewModel,
                            profile = loggedUser!!
                        )

                        2 -> WishListScreen(
                            navHostController,
                            proposalListViewModel = proposalViewModel,
                            profile = loggedUser!!
                        )

                        3 -> ProfileScreen(
                            profile = loggedUser!!,
                            navHostController,
                            proposalViewModel = proposalViewModel,
                            showTopBar = false
                        )
                    }
                }
            }
        }
    )
}


@ExperimentalMaterial3Api
@Composable
fun TopAppBar(
    profileImageUrl: String?,
    nickname: String?,
    navHostController: NavHostController,
    showWelcome: Boolean,
    onNotificationClick: () -> Unit,
    onSettingsClick: (() -> Unit)? = null,
    onProfileImageClick: () -> Unit = {}
) {
    TopAppBar(
        title = {
            if (showWelcome && nickname != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = profileImageUrl,
                        contentDescription = "Profile Image",
                        modifier = Modifier
                            .size(45.dp)
                            .clip(CircleShape)
                            .clickable { onProfileImageClick() }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Welcome, $nickname"
                    )
                }
            } else {
                Text("Profile")
            }
        },
        actions = {
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(45.dp)
                    .background(Color(0xFF2D6D72), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = onNotificationClick) {
                    Icon(
                        Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = Color.White
                    )
                }
            }
            if (!showWelcome && onSettingsClick != null) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(45.dp)
                        .background(Color(0xFF2D6D72), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = { navHostController.navigate("setting/${loggedUser?.id}") }) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    )
}
