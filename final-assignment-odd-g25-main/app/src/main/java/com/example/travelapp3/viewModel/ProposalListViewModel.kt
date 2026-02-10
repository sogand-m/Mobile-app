package com.example.travelapp3.viewModel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import com.example.travelapp3.data.ProposalStorage
import com.example.travelapp3.model.TravelProposal
import com.example.travelapp3.model.User
import com.example.travelapp3.repository.TravelProposalRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

class ProposalListViewModel : ViewModel() {

    private val _proposals = MutableStateFlow<List<TravelProposal>>(emptyList())
    val proposals: StateFlow<List<TravelProposal>> = _proposals

    private val _ownProposals = MutableStateFlow( //owned proposals
        _proposals.value.filter { it.creatorId == loggedUser!!.id }
    )

    fun addProposal(context: Context, newProposal: TravelProposal) {
        val updatedList = _proposals.value.toMutableList().apply {
            add(newProposal)
        }
        _proposals.value = updatedList
        _ownProposals.value = updatedList.filter { it.creatorId == loggedUser!!.id }
        TravelProposalRepository.uploadProposal(
            newProposal,
            onSuccess = {
                Log.d("TravelProposal", "Proposal uploaded successfully")
            },
            onFailure = { error -> Log.d("Travel proposal", error.toString())}
        );
        val previouslySaved = ProposalStorage.load(context).toMutableList()
        previouslySaved.add(newProposal)
        ProposalStorage.save(context, previouslySaved)
        val chat = mapOf(
            "id" to newProposal.id,
            "name" to newProposal.title,
            "participants" to listOf(newProposal.creatorId),
            "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        )

        FirebaseFirestore.getInstance()
            .collection("chats")
            .document(newProposal.id)
            .set(chat)
            .addOnSuccessListener {
                Log.d("Chat", "Chat created with proposal creator")
            }
            .addOnFailureListener {
                Log.e("Chat", "Failed to create chat", it)
            }

    }


    suspend fun loadProposals(context: Context) = withContext(Dispatchers.IO) {
        try {
            val proposals = TravelProposalRepository.fetchAllProposalsAwait();
            withContext(Dispatchers.Main) {
                _proposals.value = proposals
                _ownProposals.value = proposals.filter { it.creatorId == loggedUser!!.id }
            }
        } catch (e: Exception) {
            Log.e("TravelProposal", "Errore durante il fetch: ${e.message}", e)
            withContext(Dispatchers.Main) {
                _proposals.value = emptyList()
                _ownProposals.value = emptyList()
            }
        }
    }

    fun updateProposal(context: Context, updated: TravelProposal) {
        val updatedList = _proposals.value.toMutableList()
        val index = updatedList.indexOfFirst { it.id == updated.id }
        if (index != -1) {
            updatedList[index] = updated
            _proposals.value = updatedList
            _ownProposals.value = updatedList.filter { it.creatorId == loggedUser!!.id }

            val userCreated = _ownProposals.value
            ProposalStorage.save(context, userCreated)
        }
    }

    fun deleteProposal(context: Context, proposalId: String) {
        val currentProposals = ProposalStorage.load(context)
        val updatedList = currentProposals.filter { it.id != proposalId }

        _proposals.value = _proposals.value.filter { it.id != proposalId }
        _ownProposals.value = updatedList.filter { it.creatorId == loggedUser!!.id }

        TravelProposalRepository.deleteProposalById(proposalId,
            onSuccess = {}, onFailure = {e-> Log.d("Travel proposal", e.toString())});
    }

    private val _creators = mutableStateMapOf<String, User>()
    val creators: Map<String, User> = _creators

    fun loadCreator(userId: String) {
        if (_creators.containsKey(userId)) return // already loaded

        FirebaseFirestore.getInstance().collection("users").document(userId)
            .get()
            .addOnSuccessListener { doc ->
                val user = doc.toObject(User::class.java)
                if (user != null) {
                    _creators[userId] = user
                }
            }
            .addOnFailureListener { e ->
                Log.e("ProposalListViewModel", "Error loading user $userId", e)
            }
    }

    private val _wishlist = MutableStateFlow<Set<String>>(emptySet())
    val wishlist: StateFlow<Set<String>> = _wishlist

    fun toggleWishlist(proposalId: String) {
        _wishlist.value = if (_wishlist.value.contains(proposalId)) {
            _wishlist.value - proposalId
        } else {
            _wishlist.value + proposalId
        }
    }

    fun isInWishlist(proposalId: String): Boolean {
        return _wishlist.value.contains(proposalId)
    }

}
