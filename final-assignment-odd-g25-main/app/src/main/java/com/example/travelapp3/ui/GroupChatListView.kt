package com.example.travelapp3.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.travelapp3.viewModel.ChatListViewModel
import com.example.travelapp3.model.Chat


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupChatListView(navController: NavHostController, userId: String) {
    val viewModel: ChatListViewModel = viewModel()
    val chats by viewModel.userChats.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadUserChats(userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Group Chats") },
                navigationIcon = {
                    IconButton(onClick = {navController.popBackStack()}) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },)
        },

    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(chats) { chat ->
                ListItem(
                    headlineContent = { Text(chat.name) },
                    modifier = Modifier
                        .clickable {
                            navController.navigate("chat/${chat.id}")
                        }
                        .fillMaxWidth()
                        .padding(8.dp)
                )
            }
        }
    }
}
