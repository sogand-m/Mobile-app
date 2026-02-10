package com.example.travelapp3.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.travelapp3.viewModel.TravelProposalViewModel
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import coil.compose.rememberAsyncImagePainter
import com.example.travelapp3.model.Activity
import com.example.travelapp3.model.Stopover
import com.example.travelapp3.model.TravelProposal
import java.time.LocalDate
import java.util.Calendar
import java.time.format.DateTimeFormatter
import java.time.ZoneId
import com.example.travelapp3.model.TravelProposalType
import com.google.firebase.auth.FirebaseAuth

@Composable
fun customTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.Black,
    unfocusedTextColor = Color.Black,
    disabledTextColor = Color.DarkGray,
    focusedContainerColor = Color(0xFFF7F7F7),
    unfocusedContainerColor = Color(0xFFF7F7F7),
    focusedBorderColor = Color(0xFF496E5B),
    unfocusedBorderColor = Color.Gray,
    cursorColor = Color.Black,
    focusedLabelColor = Color(0xFF496E5B),
    unfocusedLabelColor = Color.Gray
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelProposalFormView(
    viewModel: TravelProposalViewModel,
    allProposals: List<TravelProposal>,
    onSave: (List<TravelProposalType>) -> Unit,
    onCancel: () -> Unit
) {
    val title = viewModel.title.collectAsState()
    val description = viewModel.description.collectAsState()
    val location = viewModel.location.collectAsState()
    val imagePath = viewModel.imagePath.collectAsState()

    val price = viewModel.price.collectAsState()
    val priceText = remember { mutableStateOf(viewModel.price.value.toString()) }
    val groupSizeInput = remember { mutableStateOf(viewModel.groupSize.value.toString()) }
    val itinerary = viewModel.itinerary.collectAsState()
    val stopLocation = remember { mutableStateOf("") }
    val stopStart = remember { mutableStateOf<LocalDate?>(null) }
    val stopEnd = remember { mutableStateOf<LocalDate?>(null) }
    val canExploreFreely = remember { mutableStateOf(false) }
    val selectedStopIndex = remember { mutableIntStateOf(0) }
    val activityName = remember { mutableStateOf("") }
    val activityDesc = remember { mutableStateOf("") }
    val startDate = viewModel.startDate.collectAsState()
    val endDate = viewModel.endDate.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {

            FirebaseStorageHelper.uploadProfilePicture(
                imageUri = uri,
                userId = FirebaseAuth.getInstance().currentUser?.uid ?: "anonymous",
                onSuccess = { downloadUrl ->
                    Log.d("UPLOAD", "Immagine caricata! URL: $downloadUrl")
                    viewModel.setImagePath(downloadUrl)
                },
                onFailure = { error ->
                    Log.e("UPLOAD", "Errore durante l'upload", error)
                    // Mostra errore all’utente
                }
            )
            //context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)

        }
    }
    val selectedTypes = remember { mutableStateOf(viewModel.eventType.value.toMutableSet()) }
    val travelDropdownExpanded = remember { mutableStateOf(false) }
    val searchText = remember { mutableStateOf("") }
    val filteredProposals = allProposals.filter {
        it.title.contains(searchText.value, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        ExposedDropdownMenuBox(
            expanded = travelDropdownExpanded.value,
            onExpandedChange = { travelDropdownExpanded.value = !travelDropdownExpanded.value }
        ) {
            OutlinedTextField(
                value = searchText.value,
                onValueChange = {
                    searchText.value = it
                    travelDropdownExpanded.value = true
                },
                label = { Text("Select travel...") },
                trailingIcon = { Icon(Icons.Default.Add, contentDescription = "Browse") },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                colors = customTextFieldColors()
            )

            ExposedDropdownMenu(
                expanded = travelDropdownExpanded.value,
                onDismissRequest = { travelDropdownExpanded.value = false }
            ) {
                filteredProposals.forEach { proposal ->
                    DropdownMenuItem(
                        text = { Text(proposal.title) },
                        onClick = {
                            // Autofill logic
                            viewModel.setTitle(proposal.title)
                            viewModel.setDescription(proposal.description)
                            viewModel.setLocation(proposal.location)
                            viewModel.setStartDate(proposal.startDate)
                            viewModel.setEndDate(proposal.endDate)
                            viewModel.setImagePath(proposal.imagePath)
                            viewModel.setPrice(proposal.price)
                            viewModel.setGroupSize(proposal.groupSize)
                            viewModel.setEventType(proposal.eventType)
                            proposal.itinerary.forEach { viewModel.addStopover(it) }

                            travelDropdownExpanded.value = false
                            searchText.value = proposal.title
                        }
                    )
                }
            }
        }

        HorizontalDivider()

        OutlinedTextField(
            value = title.value,
            onValueChange = { viewModel.setTitle(it) },
            label = { Text(
                buildAnnotatedString {
                    append("Title ")
                    withStyle(style = SpanStyle(color = Color.Red)) {
                        append("*")
                    }
                }
            ) },
            colors = customTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description.value,
            onValueChange = {viewModel.setDescription(it) },
            label = { Text(
                buildAnnotatedString {
                    append("Description ")
                    withStyle(style = SpanStyle(color = Color.Red)) {
                        append("*")
                    }
                }
            ) },
            colors = customTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = location.value,
            onValueChange = { viewModel.setLocation(it) },
            label = { Text(
                buildAnnotatedString {
                    append("Choose location ")
                    withStyle(style = SpanStyle(color = Color.Red)) {
                        append("*")
                    }
                }
            ) },
            colors = customTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy")

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    val calendar = Calendar.getInstance()
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            val selected = Calendar.getInstance()
                            selected.set(year, month, day)
                            val localDate = selected.time.toInstant()
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                            viewModel.setStartDate(localDate)
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).show()
                }
        ) {
            OutlinedTextField(
                value = startDate.value.format(dateFormatter),
                onValueChange = {},
                label = { Text("Start Date") },
                trailingIcon = {
                    Icon(Icons.Default.DateRange, contentDescription = "Pick start date")
                },
                colors = customTextFieldColors(),
                enabled = false,
                modifier = Modifier.fillMaxWidth()
            )
        }


        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = true) {
                    val calendar = Calendar.getInstance()
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            val selected = Calendar.getInstance()
                            selected.set(year, month, day)
                            val localDate = selected.time.toInstant()
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                            viewModel.setEndDate(localDate)
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).apply {
                        datePicker.minDate = viewModel.startDate.value.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    }.show()
                }
        ) {
            OutlinedTextField(
                value = endDate.value.format(dateFormatter),
                onValueChange = {},
                label = { Text("End Date") },
                trailingIcon = {
                    Icon(Icons.Default.DateRange, contentDescription = "Pick end date")
                },
                colors = customTextFieldColors(),
                enabled = false,
                modifier = Modifier.fillMaxWidth()
            )
        }





        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(Color(0xFFE0E0E0))
                .clickable {launcher.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            if(imagePath.value.isNotBlank()){
                Image(
                    painter = rememberAsyncImagePainter(imagePath.value),
                    contentDescription = "Selected Image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(MaterialTheme.shapes.medium),
                    contentScale = ContentScale.Crop
                )
            }else{
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Image",
                    tint = Color.Gray,
                    modifier = Modifier.size(32.dp)
                )
            }

        }


        OutlinedTextField(
            value = priceText.value,
            onValueChange = {
                priceText.value = it
                val parsed = it.toDoubleOrNull()
                if(parsed != null){
                    viewModel.setPrice(parsed)
                }

            },
            label = { Text(
                buildAnnotatedString {
                    append("Price ")
                    withStyle(style = SpanStyle(color = Color.Red)) {
                        append("*")
                    }
                }
            ) },
            colors = customTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        OutlinedTextField(
            value = groupSizeInput.value,
            onValueChange = { input ->
                groupSizeInput.value = input
                val parsed = input.toIntOrNull()
                if (parsed != null && parsed in 1..100) {
                    viewModel.setGroupSize(parsed)
                }
            },
            label = { Text(
                buildAnnotatedString {
                    append("Max Participants ")
                    withStyle(style = SpanStyle(color = Color.Red)) {
                        append("*")
                    }
                }
            ) },
            placeholder = { Text("e.g. 10") },
            colors = customTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Text("Itinerary", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = stopLocation.value,
            onValueChange = { stopLocation.value = it },
            label = { Text("Stop Location") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val calendar = Calendar.getInstance()
                DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        val date = LocalDate.of(year, month + 1, dayOfMonth)
                        stopStart.value = date
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            },colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF496E5B),
                contentColor = Color.White),
                ) {
                Text(stopStart.value?.toString() ?: "Pick Start Date")
            }

            Button(onClick = {
                val calendar = Calendar.getInstance()
                DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        val date = LocalDate.of(year, month + 1, dayOfMonth)
                        stopEnd.value = date
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).apply {
                    stopStart.value?.let {
                        datePicker.minDate = it.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    }
                }.show()
            },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF496E5B),
                    contentColor = Color.White),
                ) {
                Text(stopEnd.value?.toString() ?: "Pick End Date")
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = canExploreFreely.value,
                onCheckedChange = { canExploreFreely.value = it }
            )
            Text("Free to explore at this stop?")
        }

        Button(onClick = {
            if (
                stopLocation.value.isNotBlank() &&
                stopStart.value != null &&
                stopEnd.value != null
            ) {
                viewModel.addStopover(
                    Stopover(
                        location = stopLocation.value,
                        startDate = stopStart.value!!,
                        endDate = stopEnd.value!!,
                        canExploreFreely = canExploreFreely.value,
                        suggestedActivities = emptySet()
                    )
                )
                println("ciao Itinerary after add: ${viewModel.itinerary.value}")
                stopLocation.value = ""
                stopStart.value = null
                stopEnd.value = null
                canExploreFreely.value = false
            }
        },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF496E5B),
                contentColor = Color.White),
        ) {
            Text("Add Stopover")
        }
        itinerary.value.forEachIndexed { index, stop ->
            Text(
                "- ${stop.location} (${stop.startDate} to ${stop.endDate}) ${if (stop.canExploreFreely) "✓ Free" else "× Group only"}",
                style = MaterialTheme.typography.bodySmall
            )/*don't worry about the weird characters here*/
            stop.suggestedActivities.forEach { act ->
                Text("   • ${act.name}: ${act.description}", style = MaterialTheme.typography.bodySmall)
            }
        }



        var expanded by remember { mutableStateOf(false) }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                readOnly = true,
                value = itinerary.value.getOrNull(selectedStopIndex.intValue)?.location ?: "Select stop...",
                onValueChange = {},
                label = { Text("Attach Activity To Stop") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                itinerary.value.forEachIndexed { index, stop ->
                    DropdownMenuItem(
                        text = { Text(stop.location) },
                        onClick = {
                            selectedStopIndex.intValue = index
                            expanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = activityName.value,
            onValueChange = { activityName.value = it },
            label = { Text("Activity Name") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = activityDesc.value,
            onValueChange = { activityDesc.value = it },
            label = { Text("Activity Description") },
            modifier = Modifier.fillMaxWidth()
        )


        Button(
            onClick = {
                if (activityName.value.isNotBlank() && activityDesc.value.isNotBlank()) {
                    val activity = Activity(activityName.value, activityDesc.value)
                    viewModel.addActivityToStop(selectedStopIndex.intValue, activity)
                    activityName.value = ""
                    activityDesc.value = ""
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF496E5B),
                contentColor = Color.White),) {
            Text("Add Activity to Stop")
        }

        Text("Event Types", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TravelProposalType.entries.forEach { type ->
                FilterChip(
                    onClick = {
                        selectedTypes.value = selectedTypes.value.toMutableSet().apply {
                            if (contains(type)) remove(type) else add(type)
                        }
                        viewModel.setEventType(selectedTypes.value.toList())
                    },
                    label = { Text(type.name) },
                    selected = selectedTypes.value.contains(type),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF496E5B),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }




        Spacer(modifier = Modifier.height(20.dp))


        Button(
            onClick = {
                val parsedGroupSize = groupSizeInput.value.toFloatOrNull()
                val parsedDuration = java.time.temporal.ChronoUnit.DAYS.between(startDate.value, endDate.value)

                when {
                    title.value.isBlank() ->
                        Toast.makeText(context, "Title is required", Toast.LENGTH_SHORT).show()

                    description.value.isBlank() ->
                        Toast.makeText(context, "Description is required", Toast.LENGTH_SHORT).show()

                    location.value.isBlank() ->
                        Toast.makeText(context, "Location is required", Toast.LENGTH_SHORT).show()

                    imagePath.value.isBlank() ->
                        Toast.makeText(context, "Please upload an image", Toast.LENGTH_SHORT).show()

                    priceText.value.isBlank() ->
                        Toast.makeText(context, "Price is required", Toast.LENGTH_SHORT).show()

                    price.value !in 0.0..10000.0 ->
                        Toast.makeText(context, "Price must be between 0 and 10,000", Toast.LENGTH_SHORT).show()

                    parsedGroupSize == null || parsedGroupSize !in 1f..100f ->
                        Toast.makeText(context, "Group size must be between 1 and 100", Toast.LENGTH_SHORT).show()

                    parsedDuration !in 0..30 ->
                        Toast.makeText(context, "Trip duration must be 30 days or less", Toast.LENGTH_SHORT).show()

                    else -> onSave(selectedTypes.value.toList())
                }
            },
            enabled = true,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF496E5B),
                contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Publish")
        }

    }
}
