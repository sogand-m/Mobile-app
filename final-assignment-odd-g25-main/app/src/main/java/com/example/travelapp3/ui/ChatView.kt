package com.example.travelapp3.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.travelapp3.model.ChatMessage
import com.example.travelapp3.model.User
import com.example.travelapp3.repository.UserRepository
import com.example.travelapp3.viewModel.ChatViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

//private const val TAG = "ChatDebug"

private fun isNewDay(current: ChatMessage, previous: ChatMessage?): Boolean {
    if (previous == null) return true
    val fmt = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
    return fmt.format(Date(current.timestamp)) != fmt.format(Date(previous.timestamp))
}
private fun isAtBottom(listState: LazyListState, totalItems: Int): Boolean {
    if (totalItems == 0) return false
    val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
    return lastVisible != null && lastVisible >= totalItems - 1
}




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatView(
    chatId: String,
    userId: String,
    navController: NavController,
    chatViewModel: ChatViewModel = viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var chatName by remember { mutableStateOf("Group Chat") }
    var participantCount by remember { mutableIntStateOf(0) }
    var input by remember { mutableStateOf("") }
    var selectedImageIndex by remember { mutableIntStateOf(0) }
    var isModalOpen by remember { mutableStateOf(false) }

    val messages by chatViewModel.messages.collectAsState()
    val userCache = remember { mutableStateMapOf<String, User?>() }
    val selectedImages = remember { mutableStateListOf<Uri>() }
    var allImageUrls by remember { mutableStateOf<List<String>>(emptyList()) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents(),
        onResult = { uris ->
            selectedImages.clear()
            selectedImages.addAll(uris)
        }
    )



    //this is for chat title and num of participants
    LaunchedEffect(chatId) {
        FirebaseFirestore.getInstance()
            .collection("chats")
            .document(chatId)
            .get()
            .addOnSuccessListener { doc ->
                val name = doc.getString("name") ?: doc.getString("travelTitle")
                if (!name.isNullOrBlank()) chatName = name

                val participants = doc.get("participants") as? List<*>
                participantCount = participants?.size ?: 0
            }
    }


    val sendingPlaceholders = remember { mutableStateListOf<ChatMessage>() }
    var isSending by remember { mutableStateOf(false) }

    var hasScrolledInitially by remember { mutableStateOf(false) }

    LaunchedEffect(messages.size, sendingPlaceholders.size) {
        val totalItems = messages.size + sendingPlaceholders.size
        if (totalItems > 0 && !hasScrolledInitially) {
            listState.scrollToItem(totalItems - 1)
            hasScrolledInitially = true
        }
    }


    LaunchedEffect(messages.size, sendingPlaceholders.size) {
        val totalItems = messages.size + sendingPlaceholders.size
        if (totalItems == 0) return@LaunchedEffect

        val lastMsg = messages.lastOrNull()

        val shouldScroll = isAtBottom(listState, totalItems - 1) ||
                (lastMsg?.senderId == userId) ||
                sendingPlaceholders.isNotEmpty()

        if (shouldScroll) {
            scope.launch {
                listState.scrollToItem(totalItems - 1)
            }
        }
    }




    val ime = WindowInsets.ime
    val density = LocalDensity.current

    var lastImeHeightDp by remember { mutableStateOf(0.dp) }

    LaunchedEffect(ime.getBottom(density)) {
        val imeHeightDp = with(density) { ime.getBottom(density).toDp() }
        val delta = imeHeightDp - lastImeHeightDp
        lastImeHeightDp = imeHeightDp

        if (delta != 0.dp) {
            val offsetPx = with(density) { delta.toPx() }

            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val isAtBottom = lastVisibleIndex >= messages.size - 1

            if (delta < 0.dp && isAtBottom) {
                listState.scrollToItem(messages.size - 1)
            } else {
                listState.scrollBy(offsetPx)
            }
        }
    }

    //Start/stop listening for new messages
    LaunchedEffect(chatId) { chatViewModel.startListening(chatId) }
    DisposableEffect(Unit) { onDispose { chatViewModel.stopListening() } }

    val visibleDate by remember {
        derivedStateOf {
            val index = listState.firstVisibleItemIndex
            messages.getOrNull(index)?.timestamp?.let {
                SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it))
            }
        }
    }
    var showFloatingDate by remember { mutableStateOf(false) }
    val isScrolling = listState.isScrollInProgress

    val scrollTimeout = 1000L // 1 second

    LaunchedEffect(isScrolling) {
        if (isScrolling) {
            showFloatingDate = true
        } else {
            delay(scrollTimeout)
            showFloatingDate = false
        }
    }
    if (isModalOpen) {
        FullscreenImageModal(
            imageUrls = allImageUrls,
            initialIndex = selectedImageIndex,
            onClose = { isModalOpen = false }
        )
    }

    val imageLoader = ImageLoader(context)

    LaunchedEffect(isModalOpen) {
        if (isModalOpen) {
            allImageUrls.forEach { url ->
                val request = ImageRequest.Builder(context)
                    .data(url)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .build()
                imageLoader.enqueue(request)
            }
        }
    }



    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = chatName,
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "$participantCount participants",
                            color = Color.White.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {navController.popBackStack()}) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF496E5B),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                modifier = Modifier.clickable {
                    navController.navigate("chatInfo/$chatId")
                },
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedVisibility(
                visible = showFloatingDate,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(2f)
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(16.dp),
                    tonalElevation = 4.dp
                ) {
                    Text(
                        text = visibleDate.orEmpty(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .zIndex(1f)
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    reverseLayout = false
                ) {
                    itemsIndexed(messages) { index, msg ->

                        val prevMsg = messages.getOrNull(index - 1)

                        if (isNewDay(msg, prevMsg)) {
                            DateHeader(msg.timestamp)
                        }
                        var senderNickname by remember { mutableStateOf<String?>(null) }

                        LaunchedEffect(msg.senderId) {
                            if (msg.senderId != userId && userCache[msg.senderId] == null) {
                                val result = UserRepository.getUserById(msg.senderId).getOrNull()
                                userCache[msg.senderId] = result
                                senderNickname = result?.nickname
                            } else {
                                senderNickname = userCache[msg.senderId]?.nickname
                            }
                        }

                        ChatMessageRow(
                            msg = msg,
                            isOwnMessage = msg.senderId == userId,
                            senderNickname = senderNickname,
                            senderImageUrl = userCache[msg.senderId]?.imageURL,
                            navController = navController,
                            onImageClick = { clickedUrl ->
                                val urls = messages.flatMap { it.imageUrls ?: emptyList() }
                                allImageUrls = urls
                                selectedImageIndex = urls.indexOf(clickedUrl)
                                isModalOpen = true
                            }
                        )
                    }
                    items(sendingPlaceholders) { placeholderMsg ->
                        ChatMessageRow(
                            msg = placeholderMsg,
                            isOwnMessage = true,
                            senderNickname = null,
                            senderImageUrl = null,
                            navController = navController,
                            onImageClick = {} // prevent image click during upload
                        )
                    }
                }

                if (selectedImages.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(selectedImages) { index, uri ->
                            Box(modifier = Modifier.size(80.dp)) {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Selected Image",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                IconButton(
                                    onClick = { selectedImages.removeAt(index) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(20.dp)
                                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove image",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { imagePickerLauncher.launch("image/*")
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = "Send Image"
                        )
                    }

                    TextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Enter message...") },
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            if (input.isNotBlank() || selectedImages.isNotEmpty()) {
                                isSending = true
                                val storageRef = FirebaseStorage.getInstance().reference

                                val imagesToSend = selectedImages.toList()
                                selectedImages.clear()
                                val tempPlaceholders = if (imagesToSend.isEmpty()) {
                                    listOf(
                                        ChatMessage(
                                            senderId = userId,
                                            message = input,
                                            imageUrls = null
                                        )
                                    )
                                } else {
                                    imagesToSend.mapIndexed { index, _ ->
                                        ChatMessage(
                                            senderId = userId,
                                            message = if (index == imagesToSend.lastIndex) input else "",
                                            imageUrls = listOf("uploading...")
                                        )
                                    }
                                }

                                sendingPlaceholders.addAll(tempPlaceholders)
                                input = ""


                                coroutineScope.launch {
                                    if (imagesToSend.isEmpty()) {
                                        val msg = ChatMessage(
                                            senderId = userId,
                                            message = tempPlaceholders[0].message,
                                            imageUrls = null
                                        )
                                        chatViewModel.sendMessage(chatId, msg)
                                        sendingPlaceholders.remove(tempPlaceholders[0])
                                    } else {
                                        for ((index, uri) in imagesToSend.withIndex()) {
                                            val fileName =
                                                "${System.currentTimeMillis()}_${uri.hashCode()}.jpg"
                                            val imageRef =
                                                storageRef.child("chatImages/$chatId/$fileName")
                                            val uploadTask = imageRef.putFile(uri)
                                            val downloadUrl = uploadTask.continueWithTask { task ->
                                                if (!task.isSuccessful) throw task.exception
                                                    ?: Exception("Upload failed")
                                                imageRef.downloadUrl
                                            }.await()

                                            //Prefetch here
                                            val request = ImageRequest.Builder(context)
                                                .data(downloadUrl)
                                                .diskCachePolicy(CachePolicy.ENABLED)
                                                .memoryCachePolicy(CachePolicy.ENABLED)
                                                .build()
                                            imageLoader.enqueue(request)

                                            val msg = ChatMessage(
                                                senderId = userId,
                                                message = tempPlaceholders[index].message,
                                                imageUrls = listOf(downloadUrl.toString())
                                            )
                                            chatViewModel.sendMessage(chatId, msg)
                                            sendingPlaceholders.remove(tempPlaceholders[index])
                                        }
                                    }

                                    isSending = false
                                }
                            }
                        },
                        enabled = !isSending,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF496E5B),
                            contentColor = Color.White)
                    ) {
                        Text("Send")
                    }
                }
            }
        }
    }
}

@Composable
fun DateHeader(timestamp: Long) {
    val formattedDate = remember(timestamp) {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(timestamp))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Surface(
            color = Color.LightGray,
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 2.dp
        ) {
            Text(
                text = formattedDate,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}


@Composable
fun ChatMessageRow(
    msg: ChatMessage,
    isOwnMessage: Boolean,
    senderNickname: String?,
    senderImageUrl: String?,
    navController: NavController,
    onImageClick: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalArrangement = if (isOwnMessage) Arrangement.End else Arrangement.Start
    ) {
        if (!isOwnMessage) {
            AsyncImage(
                model = senderImageUrl,
                contentDescription = "User Image",
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable {
                        navController.navigate("profileView/${msg.senderId}")
                    }
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier
                .background(
                    if (isOwnMessage) Color(0xFFD1F5C2) else Color.White,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(8.dp)
                .widthIn(max = 280.dp)
        ) {
            if (!isOwnMessage) {
                Text(
                    text = senderNickname ?: "Unknown",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        navController.navigate("profileView/${msg.senderId}")
                    }
                )
            }

            msg.imageUrls?.forEach { url ->
                Box(
                    modifier = Modifier
                        .size(250.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onImageClick(url) }
                ) {
                    AsyncImage(
                        model = url,
                        contentDescription = "Sent Image",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (msg.message.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = msg.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(msg.timestamp)),
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.End)
            )
        }

        if (isOwnMessage) {
            Spacer(modifier = Modifier.width(8.dp))
        }
    }
}

