package com.example.travelapp3.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.travelapp3.model.Notification
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun Notifications(navController: NavHostController, notifications: List<Notification>) {
    val mutNotifications = remember { mutableStateListOf<Notification>().apply { addAll(notifications) } }

    Scaffold(
        topBar = {
            CustomAppBar(
                title = "Notifications",
                navController = navController,
                showBackButton = true,
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(45.dp)
                            .background(Color(0xFF2D6D72), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ){
                        IconButton(onClick = { mutNotifications.clear() }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Dismiss all notifications",
                                tint = Color.White
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = padding,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            items(mutNotifications) { notification ->
                NotificationCard(
                    notification,
                    onDelete = {
                        mutNotifications.remove(notification)
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun NotificationCard(notification: Notification,  onDelete: () -> Unit) {
    val context =  LocalContext.current
    val isRead = remember { mutableStateOf(notification.isRead) }
    val dateFormatter = DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.ENGLISH)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = if (isRead.value) Color.White else MaterialTheme.colorScheme.secondaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = {
            isRead.value = true
            notification.isRead = true
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(notification.deepLink))
            context.startActivity(intent)
        }
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            val imagePath = notification.relatedProposal?.imagePath
            val resId = imagePath?.let {
                context.resources.getIdentifier(it, "drawable", context.packageName)
            }

            if (resId != null && resId != 0) {
                AsyncImage(
                    model = resId,
                    contentDescription = "Travel proposal image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notification icon",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column (
                modifier = Modifier.weight(1f)
            ){
                Text(notification.message, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(notification.timestamp.format(dateFormatter), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
            Spacer(modifier = Modifier.width(3.dp))
            IconButton(
                onClick = {
                    onDelete()
                }
            ){
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = "Dismiss notification",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp),
                    )
            }
        }
    }
}