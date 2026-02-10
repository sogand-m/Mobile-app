package com.example.travelapp3.ui

import android.app.AlertDialog
import android.net.Uri
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.travelapp3.model.User
import com.example.travelapp3.model.isValidEmail
import com.example.travelapp3.model.isValidFullName
import com.example.travelapp3.model.isValidNickname
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import androidx.compose.material3.SheetState
import androidx.compose.runtime.MutableState
import androidx.compose.ui.draw.clip
import coil.compose.AsyncImage
import kotlinx.coroutines.CoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.travelapp3.data.allAvatars
import com.example.travelapp3.viewModel.UserViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.example.travelapp3.viewModel.loggedUser


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    viewModel: UserViewModel,
    profile: User,
    navHostController: NavHostController) {
    val mutableProfile = remember { mutableStateOf(profile) }
    val showMenu = remember { mutableStateOf(false) }
    val showCamera = remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()


    val pickMedia =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                FirebaseStorageHelper.uploadProfilePicture(
                    imageUri = uri,
                    userId = FirebaseAuth.getInstance().currentUser?.uid ?: "anonymous",
                    onSuccess = { downloadUrl ->
                        Log.d("UPLOAD", "Immagine caricata! URL: $downloadUrl")
                        Log.d("camera", "onImageCaptured: $uri")
                        mutableProfile.value=  mutableProfile.value.copy(imageURL = downloadUrl.toString())
                        showCamera.value = false

                    },
                    onFailure = { error ->
                        Log.e("UPLOAD", "Errore durante l'upload", error)
                        // Mostra errore all’utente
                    }
                )

                showMenu.value = false
            } else {
                Log.d("PhotoPicker", "No media selected")
            }
        }
    val cameraExecutor = Executors.newSingleThreadExecutor()


    val fullName = rememberSaveable { mutableStateOf(profile.fullName) }
    val nickname = rememberSaveable { mutableStateOf(profile.nickname) }
    val email = rememberSaveable { mutableStateOf(profile.email) }
    val type = rememberSaveable { mutableStateOf(profile.type) }
    val bio = rememberSaveable { mutableStateOf(profile.bio) }


    Scaffold (
        topBar = {
            EditAppBar(
                title = "Edit Profile",
                navController = navHostController,
                showBackButton = true,
                onNotificationClick = { navHostController.navigate("notifications") },
            )
    }
    ) { innerPadding ->

        Column(
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showCamera.value) {
                CameraWithPermission (
                    executor = cameraExecutor,
                    onImageCaptured = { uri: Uri ->
                        FirebaseStorageHelper.uploadProfilePicture(
                            imageUri = uri,
                            userId = FirebaseAuth.getInstance().currentUser?.uid ?: "anonymous",
                            onSuccess = { downloadUrl ->
                                Log.d("UPLOAD", "Immagine caricata! URL: $downloadUrl")
                                Log.d("camera", "onImageCaptured: $uri")
                                mutableProfile.value=  mutableProfile.value.copy(imageURL = downloadUrl.toString())
                                showCamera.value = false

                            },
                            onFailure = { error ->
                                Log.e("UPLOAD", "Errore durante l'upload", error)
                                // Mostra errore all’utente
                            }
                        )

                    },
                    onError = {
                        showCamera.value = false
                    },
                    onClose = {
                        showCamera.value = false
                    }
                )

            }


            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 25.dp)
            ) {
                ProfilePhoto(profile = mutableProfile.value, size = 100)

                TextButton(onClick = {
                    coroutineScope.launch { sheetState.show() }
                }) {
                    Text(text = "Modify photo")
                }

                AvatarBottomSheet(
                    sheetState = sheetState,
                    coroutineScope = coroutineScope,
                    pickMedia = pickMedia,
                    showCamera = showCamera,
                    onAvatarSelected = {
                        Log.d("AvatarSelected", "Selezionato avatar con ID: $it")
                        mutableProfile.value = mutableProfile.value.copy(imageURL = it.toString())

                    }
                )


            }

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                OutlinedTextField(
                    value = fullName.value,
                    onValueChange = { fullName.value = it },
                    label = { Text("Full Name", color = Color.Black) },
                    colors = customTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.None,
                        autoCorrect = false
                    ),
                    isError = !isValidFullName(fullName.value),
                    supportingText = {
                        if (!isValidFullName(fullName.value)) {
                            Text("Full Name is not valid")
                        }
                    }
                )

                OutlinedTextField(
                    value = nickname.value,
                    onValueChange = { nickname.value = it },
                    label = { Text("Nickname", color = Color.Black) },
                    colors = customTextFieldColors(),
                    isError = !isValidNickname(nickname.value),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 25.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.None,
                        autoCorrect = false
                    ),
                    supportingText = {
                        if (!isValidNickname(nickname.value)) {
                            Text("Nickname is already in use")
                        }
                    }
                )

                OutlinedTextField(
                    enabled = false,
                    value = email.value,
                    onValueChange = { email.value = it },
                    label = { Text("Email", color = Color.LightGray) },
                    colors = customTextFieldColors(),
                    isError = !isValidEmail(email.value),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 25.dp),
                    supportingText = {
                        if (!isValidEmail(email.value)) {
                            Text("Incorrect email format.")
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.None,
                        autoCorrect = false
                    ),
                )

                TypeDropdown(type)

                OutlinedTextField(
                    value = bio.value,
                    onValueChange = { bio.value = it },
                    label = { Text("Bio", color = Color.Black) },
                    colors = customTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 25.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.None,
                        autoCorrect = false
                    )
                )

                Button(
                    onClick = {

                        if (!isValidFullName(fullName.value) ||
                            !isValidEmail(email.value) ||
                            !isValidNickname(nickname.value)
                        ) {

                            val builder: AlertDialog.Builder =
                                AlertDialog.Builder(navHostController.context)
                            builder
                                .setTitle("Invalid data")
                                .setMessage("Please ensure the data meets the required format.")
                                .setPositiveButton("Okay", null)
                            val dialog: AlertDialog = builder.create()
                            dialog.show()
                            return@Button
                        }

                        // Update original profile
                        mutableProfile.value.fullName = fullName.value
                        mutableProfile.value.nickname = nickname.value
                        mutableProfile.value.type = type.value
                        mutableProfile.value.bio = bio.value

                        coroutineScope.launch {
                            viewModel.updateUser(mutableProfile.value)
                            loggedUser = mutableProfile.value
                            navHostController.popBackStack()
                        }

                        // Go back to profile screen

                    },
                    modifier = Modifier
                        .padding(top = 35.dp)
                        .fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF496E5B),
                        contentColor = Color.White
                    )
                ) {
                    Text("Save")
                }
            }

            BackHandler {
                if (!isValidFullName(fullName.value) || !isValidEmail(email.value) || !isValidNickname(
                        nickname.value
                    )
                ) {
                    val builder = AlertDialog.Builder(navHostController.context)
                    builder
                        .setTitle("Invalid Data")
                        .setMessage("Please ensure all fields are correctly filled before leaving.")
                        .setPositiveButton("Okay", null)
                    val dialog: AlertDialog = builder.create()
                    dialog.show()
                } else {
                    mutableProfile.value.fullName = fullName.value
                    mutableProfile.value.nickname = nickname.value
                    mutableProfile.value.type = type.value
                    mutableProfile.value.bio = bio.value


                    navHostController.popBackStack()

                }
            }
        }
    }
}


@Composable
fun ProfilePhoto(profile: User, size: Int){
    val name = getInitials(profile.fullName)
    Box(
        modifier = Modifier
            .clip(
                CircleShape
            )
            .background(color = Color.Gray)
            .size(size.dp)

    ) {
        if (profile.imageURL == null) {
            Text(name, modifier = Modifier.align(alignment = Alignment.Center))
        } else {
            AsyncImage(
                model = profile.imageURL,
                contentDescription = "ProfilePhoto",
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AvatarBottomSheet(
    sheetState: SheetState,
    coroutineScope: CoroutineScope,
    pickMedia: ManagedActivityResultLauncher<PickVisualMediaRequest, Uri?>,
    showCamera: MutableState<Boolean>,
    onAvatarSelected: (String) -> Unit,
){
    var showAvatarSelection by remember { mutableStateOf(false) }

    if (sheetState.isVisible) {
        ModalBottomSheet(
            onDismissRequest = {
                coroutineScope.launch {
                    sheetState.hide()
                    showAvatarSelection = false
                }
            },
            sheetState = sheetState
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (showAvatarSelection) {
                    Text("Choose an Avatar", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    val avatars = allAvatars
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    ) {
                        itemsIndexed(avatars) { index, avatarRes ->
                            AsyncImage(
                                model = avatarRes,
                                contentDescription = "Example image",

                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(72.dp)

                                    .clickable {
                                        onAvatarSelected(avatarRes)
                                        coroutineScope.launch {
                                            sheetState.hide()
                                            showAvatarSelection = false
                                        }
                                    }

                            )

                        }
                    }
                } else {
                    TextButton(onClick = {
                        showAvatarSelection = true
                    }) {
                        Text("Select an avatar")
                    }
                    TextButton(onClick = {
                        pickMedia.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                        coroutineScope.launch { sheetState.hide() }
                    }) {
                        Text("Select an image from the gallery")
                    }
                    TextButton(onClick = {
                        showCamera.value = true
                        coroutineScope.launch { sheetState.hide() }
                    }) {
                        Text("Take a photo")
                    }
                }
            }
        }
    }
}


@ExperimentalMaterial3Api
@Composable
fun EditAppBar(
    title: String,
    showBackButton: Boolean = true,
    navController: NavHostController,
    onNotificationClick: () -> Unit
) {
    androidx.compose.material3.TopAppBar(
        title = {
            Text(title)
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(onClick = {
                    navController.popBackStack()
                }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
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
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TypeDropdown(type: MutableState<String>) {
    val options = listOf("Adventurer", "Relaxation Seeker", "Culture Lover")
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 25.dp)
    ) {
        OutlinedTextField(
            value = type.value,
            onValueChange = {},
            readOnly = true,
            label = { Text("Experience Type", color = Color.Black) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = customTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { selectionOption ->
                DropdownMenuItem(
                    text = { Text(selectionOption) },
                    onClick = {
                        type.value = selectionOption
                        expanded = false
                    }
                )
            }
        }
    }
}
