package com.example.travelapp3.repository

import com.example.travelapp3.mapper.TravelProposalMapper
import com.example.travelapp3.model.TravelProposal
import com.example.travelapp3.model.TravelProposalDTO
import com.example.travelapp3.model.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.toObject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

object TravelProposalRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val proposalsCollection = firestore.collection("travelProposals")

    fun deleteProposalById(
        proposalId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val documentId = proposalId.toString()

        FirebaseFirestore.getInstance()
            .collection("travelProposals")
            .document(documentId)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }
    fun fetchProposalById(
        proposalId: String,
        onSuccess: (TravelProposal) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        UserRepository.fetchAllUsers(
            onSuccess = { allUsers ->
                proposalsCollection
                    .whereEqualTo("id", proposalId.toString())
                    .get()
                    .addOnSuccessListener { result ->
                        val doc = result.documents.firstOrNull()
                        val dto = doc!!.toObject(TravelProposalDTO::class.java)
                        val creator = allUsers.find { it.id.toString() == dto?.creatorId }

                        if (dto != null && creator != null) {
                            val proposal = TravelProposalMapper.fromDTO(dto)
                            onSuccess(proposal)
                        } else {
                            onFailure(Exception("Proposal not found or invalid format"))
                        }
                    }
                    .addOnFailureListener { onFailure(it) }
            },
            onFailure = onFailure
        )
    }

    fun updateProposal(
        proposal: TravelProposal,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val dto = TravelProposalMapper.toDTO(proposal)
        val documentId = proposal.id.toString()

        proposalsCollection.document(documentId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    proposalsCollection.document(documentId)
                        .set(dto, SetOptions.merge())
                        .addOnSuccessListener { onSuccess() }
                        .addOnFailureListener { onFailure(it) }
                } else {
                    onFailure(Exception("Proposal with ID $documentId does not exist."))
                }
            }
            .addOnFailureListener { onFailure(it) }
    }
    fun uploadProposal(
        proposal: TravelProposal,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val dto = TravelProposalMapper.toDTO(proposal)
        val documentId = proposal.id.toString()

        proposalsCollection.document(documentId)
            .set(dto, SetOptions.merge())
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    suspend fun fetchAllProposalsAwait(): List<TravelProposal> = suspendCoroutine { cont ->
        fetchAllProposals(
            onSuccess = { cont.resume(it) },
            onFailure = { cont.resumeWithException(it) }
        )
    }

    fun fetchAllProposals(
        onSuccess: (List<TravelProposal>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        UserRepository.fetchAllUsers(
            onSuccess = { allUsers ->
                proposalsCollection.get()
                    .addOnSuccessListener { result ->
                        val proposals = result.documents.mapNotNull { doc ->
                            val dto = doc.toObject(TravelProposalDTO::class.java)
                            val creator = allUsers.find { it.id.toString() == dto?.creatorId }
                            if (dto != null && creator != null) {
                                TravelProposalMapper.fromDTO(dto)
                            } else {
                                null // Skip malformed entries
                            }
                        }
                        onSuccess(proposals)
                    }
                    .addOnFailureListener { onFailure(it) }
            },
            onFailure = onFailure
        )
    }

    // I still hsve to add stuff here
}
