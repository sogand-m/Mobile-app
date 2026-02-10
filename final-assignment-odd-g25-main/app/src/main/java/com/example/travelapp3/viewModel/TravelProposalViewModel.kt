package com.example.travelapp3.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.travelapp3.model.TravelProposal
import com.example.travelapp3.model.Activity
import com.example.travelapp3.model.Continent
import com.example.travelapp3.model.Stopover
import com.example.travelapp3.model.TravelProposalType
import com.example.travelapp3.model.User
import com.example.travelapp3.repository.TravelProposalRepository
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

class TravelProposalViewModel(private val proposal: TravelProposal): ViewModel(){
    private val _id = MutableStateFlow(proposal.id)
    private val _title = MutableStateFlow(proposal.title)
    private val _description = MutableStateFlow(proposal.description)
    private val _eventType = MutableStateFlow(proposal.eventType)
    private val _imagePath = MutableStateFlow(proposal.imagePath)
    private val _creatorId = MutableStateFlow(proposal.creatorId)
    private val _location = MutableStateFlow(proposal.location)
    private val _startDate = MutableStateFlow(proposal.startDate)
    private val _endDate = MutableStateFlow(proposal.endDate)
    private val _itinerary = MutableStateFlow(proposal.itinerary)
    private val _activities = MutableStateFlow(proposal.activities)
    private val _price = MutableStateFlow(proposal.price)
    private val _participants = MutableStateFlow(proposal.participants)
    private val _rejectedParticipants = MutableStateFlow(proposal.rejectedParticipants)
    private val _pendingParticipants = MutableStateFlow(proposal.pendingParticipants)

    private val _groupSize = MutableStateFlow(proposal.groupSize)
    private val _isOwnedByUser = MutableStateFlow(proposal.creatorId == loggedUser!!.id)
    // Publicly exposed state flows
    val id: StateFlow<String> = _id
    val title: StateFlow<String> = _title
    val description: StateFlow<String>  = _description
    val eventType: StateFlow<List<TravelProposalType>> = _eventType
    val imagePath: StateFlow<String> = _imagePath
    val creatorId: StateFlow<String>  = _creatorId
    val location: StateFlow<String>  = _location
    val startDate: StateFlow<LocalDate>  = _startDate
    val endDate: StateFlow<LocalDate>  = _endDate
    val itinerary: StateFlow<List<Stopover>>  = _itinerary
    val activities: StateFlow<List<Activity>>  = _activities
    val price: StateFlow<Double>  = _price
    val participants: StateFlow<MutableSet<String>>  = _participants
    val pendingParticipants: StateFlow<MutableSet<String>>  = _pendingParticipants
    val rejectedParticipants: StateFlow<MutableSet<String>>  = _rejectedParticipants

    val groupSize: StateFlow<Int>  = _groupSize
    val isOwnedByUser: StateFlow<Boolean> = _isOwnedByUser

    fun setTitle(value: String) {
        _title.value = value
    }

    fun setDescription(value: String) {
        _description.value = value
    }

    fun setLocation(value: String) {
        _location.value = value
    }

    fun setPrice(value: Double) {
        _price.value = value
    }

    fun setStartDate(value: LocalDate) {
        _startDate.value = value
    }

    fun setEndDate(value: LocalDate) {
        _endDate.value = value
    }

    fun setImagePath(path: String){
        _imagePath.value = path
    }

    fun setGroupSize(value: Int) {
        _groupSize.value = value
    }

    fun addStopover(stop: Stopover) {
        _itinerary.value += stop
    }

    fun removeStopover(index: Int) {
        _itinerary.value = _itinerary.value.toMutableList().apply { removeAt(index) }
    }

    fun addActivityToStop(index: Int, activity: Activity) {
        val currentStops = _itinerary.value.toMutableList()
        val stop = currentStops.getOrNull(index)
        if (stop != null) {
            val updated = stop.copy(
                suggestedActivities = stop.suggestedActivities + activity
            )
            currentStops[index] = updated
            _itinerary.value = currentStops
        }
    }

    fun setEventType(value: List<TravelProposalType>) {
        _eventType.value = value
    }

    fun setContinent(value: Continent) {
        _location.value = value.name
    }

    fun toProposal(eventTypes: List<TravelProposalType>): TravelProposal {
        return TravelProposal(
            id = proposal.id,
            title = title.value,
            description = description.value,
            location = location.value,
            price = price.value,
            startDate = startDate.value,
            endDate = endDate.value,
            groupSize = groupSize.value,
            eventType = eventTypes,
            imagePath = imagePath.value,
            continent = proposal.continent,
            itinerary = itinerary.value,
            activities = activities.value,
            participants = proposal.participants,
            creatorId = proposal.creatorId,

            pendingParticipants = proposal.pendingParticipants,
            rejectedParticipants = proposal.rejectedParticipants
        )
    }


    fun joinGroup(userId: String){
        val newPending = _pendingParticipants.value.toMutableSet()
        newPending.add(userId)
        _pendingParticipants.value = newPending
        proposal.pendingParticipants = newPending;
        TravelProposalRepository.updateProposal(
            proposal = this.proposal,
            onSuccess = {
                Log.d("TravelProposalViewModel", "Utente aggiunto al gruppo")
            },
            onFailure = {
                Log.e("TravelProposalViewModel", "Errore durante aggiornamento Firestore", it)
            }
        )
    }

    fun cancelRequest(userId: String) {
        _pendingParticipants.value = (_pendingParticipants.value - userId).toMutableSet()
    }

    fun acceptUser(userId: String) {
        val newPending = _pendingParticipants.value.toMutableSet()
        newPending.remove(userId)
        _pendingParticipants.value = newPending

        val newParticipants = _participants.value.toMutableSet()
        newParticipants.add(userId)
        _participants.value = newParticipants
        proposal.participants = newParticipants;
        proposal.pendingParticipants = newPending;
        TravelProposalRepository.updateProposal(
            proposal = proposal,
            onSuccess = {
                Log.d("TravelProposalViewModel", "Utente accettato")
                //add or update chat in firestore here
                val db = FirebaseFirestore.getInstance()
                val chatRef = db.collection("chats").document(proposal.id)

                chatRef.get().addOnSuccessListener { snapshot ->
                    if(snapshot.exists()){
                        //chat exists, update participants
                        chatRef.update("participants", FieldValue.arrayUnion(userId))
                            .addOnSuccessListener {
                                Log.d("Chat", "User added to existing chat")
                            }
                            .addOnFailureListener {
                                Log.e("Chat", "Failed to add user to chat", it)
                            }
                    }else{
                        //chat doesn't exist, create new chat
                        val newChat = mapOf(
                            "id" to proposal.id,
                            "name" to proposal.title,
                            "participants" to listOf(proposal.creatorId, userId),
                            "createdAt" to FieldValue.serverTimestamp()
                        )

                        chatRef.set(newChat)
                            .addOnSuccessListener {
                                Log.d("Chat", "New chat created fot travel proposal")
                            }
                            .addOnFailureListener {
                                Log.e("Chat", "Failed to create new chat", it)
                            }
                    }
                }.addOnFailureListener {
                    Log.e("Chat", "Failed to retrieve chat", it)
                }
            },
            onFailure = {
                Log.e("TravelProposalViewModel", "Error during Firestore update", it)
            }
        )
    }

    fun rejectUser(userId: String) {
        val newPending = _pendingParticipants.value.toMutableSet()
        newPending.remove(userId)
        _pendingParticipants.value = newPending

        val newRejected = _rejectedParticipants.value.toMutableSet()
        newRejected.add(userId)
        _rejectedParticipants.value = newRejected
        proposal.rejectedParticipants = newRejected;
        proposal.pendingParticipants = newPending;
        TravelProposalRepository.updateProposal(
            proposal = proposal,
            onSuccess = {
                // eventualmente logga o mostra snackbar
            },
            onFailure = {
                Log.e("TravelProposalViewModel", "Errore durante aggiornamento Firestore", it)
            }
        )
    }


}

/*class TravelProposalViewModelFactory(private val proposal: TravelProposal) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TravelProposalViewModel::class.java)) {
            return TravelProposalViewModel(proposal) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}*/