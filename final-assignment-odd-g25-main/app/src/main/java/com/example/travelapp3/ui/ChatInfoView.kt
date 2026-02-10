package com.example.travelapp3.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.travelapp3.model.User
import com.example.travelapp3.repository.UserRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatInfoScreen(chatId: String, navController: NavController) {
    val context = LocalContext.current
    var chatName by remember { mutableStateOf("Group Chat") }
    var chatImage by remember { mutableStateOf<String?>(null) }
    var participants by remember { mutableStateOf<List<User>>(emptyList()) }

    LaunchedEffect(chatId) {
        val db = FirebaseFirestore.getInstance()

        val chatDoc = db.collection("chats").document(chatId).get().await()
        chatName = chatDoc.getString("name") ?: chatDoc.getString("travelTitle") ?: "Group Chat"

        val creatorId = chatDoc.getString("creatorId")
        val participantIds = chatDoc.get("participants") as? List<String> ?: emptyList()
        val allUserIds = (listOfNotNull(creatorId) + participantIds).distinct()

        val proposalDoc = db.collection("travelProposals").document(chatId).get().await()
        chatImage = proposalDoc.getString("imagePath")

        val fetchedUsers = allUserIds.mapNotNull { id ->
            UserRepository.getUserById(id).getOrNull()
        }

        participants = fetchedUsers.sortedByDescending { it.id == creatorId }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chat Info") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            if (!chatImage.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(context).data(chatImage).build(),
                    contentDescription = "Chat Image",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .align(Alignment.CenterHorizontally)
                )
            } else {
                // fallback uin case it goes crazy
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Default Chat Image",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .align(Alignment.CenterHorizontally)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = chatName,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${participants.size} participants",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                participants.forEachIndexed { index, user ->
                    item {
                        ParticipantItem(user = user, isCreator = (index == 0), navController = navController)
                    }
                }
            }
        }
    }
}

@Composable
fun ParticipantItem(user: User, isCreator: Boolean, navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { navController.navigate("profileView/${user.id}")},
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = user.imageURL,
            contentDescription = null,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = user.nickname, fontWeight = FontWeight.SemiBold)
            if (isCreator) {
                Text(
                    text = "Creator",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
