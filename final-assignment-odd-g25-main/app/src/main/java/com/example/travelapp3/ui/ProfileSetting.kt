package com.example.travelapp3.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.travelapp3.model.User
import com.example.travelapp3.viewModel.loggedUser
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

@Composable
fun ProfileSetting(
    profile: User,
    navHostController: NavHostController,
    showTopBar: Boolean = true
){
    Scaffold(
        topBar = {
            if (showTopBar) {
                CustomAppBar(
                    title = "Setting",
                    navController = navHostController,
                    showBackButton = true,
                    actions = {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(45.dp)
                                .background(Color(0xFF2D6D72), shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ){
                            IconButton(onClick = { navHostController.navigate("notifications") }) {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = "Notification",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                )
            }
        }
    ){ innerPadding ->

       Column(
           modifier = Modifier
               .fillMaxSize()
               .padding(innerPadding)
               .padding(horizontal = 20.dp, vertical = 40.dp)
       ) {

               Button(
                   onClick = { navHostController.navigate("edit_profile") },
                   modifier = Modifier
                       .fillMaxWidth()
                       .padding(horizontal = 24.dp),
                   shape = RoundedCornerShape(12.dp),
                   colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D6D72))
               ) {
                   Text(
                       text = "Edit Profile",
                       style = MaterialTheme.typography.titleLarge,
                       color = Color.White
                   )
               }


               Spacer(modifier = Modifier.height(40.dp))



               LogoutButton(navHostController)

       }
    }
}