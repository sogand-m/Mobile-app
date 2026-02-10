package com.example.travelapp3.mapper

import com.example.travelapp3.model.*
import java.time.LocalDate

object TravelProposalMapper {

    fun toDTO(proposal: TravelProposal): TravelProposalDTO {
        return TravelProposalDTO(
            id = proposal.id.toString(),
            title = proposal.title,
            description = proposal.description,
            eventType = proposal.eventType.map { it.name },
            imagePath = proposal.imagePath,
            creatorId = proposal.creatorId.toString(),
            location = proposal.location,
            continent = proposal.continent.name,
            startDate = proposal.startDate.toString(),
            endDate = proposal.endDate.toString(),
            groupSize = proposal.groupSize,
            itinerary = proposal.itinerary.map { stopover ->
                StopoverDTO(
                    location = stopover.location,
                    startDate = stopover.startDate.toString(),
                    endDate = stopover.endDate.toString(),
                    suggestedActivities = stopover.suggestedActivities.map {
                        ActivityDTO(name = it.name, description = it.description)
                    },
                    canExploreFreely = stopover.canExploreFreely
                )
            },
            activities = proposal.activities.map {
                ActivityDTO(name = it.name, description = it.description)
            },
            price = proposal.price,
            participantsIds = proposal.participants.toList(),
        rejectedParticipantsIds = proposal.rejectedParticipants.toList(),
            pendingParticipantsIds = proposal.pendingParticipants.toList()
        )
    }

    fun fromDTO(dto: TravelProposalDTO): TravelProposal {

        return TravelProposal(
            id = dto.id.toString(),
            title = dto.title,
            description = dto.description,
            eventType = dto.eventType.mapNotNull { runCatching { TravelProposalType.valueOf(it) }.getOrNull() },
            imagePath = dto.imagePath,
            creatorId = dto.creatorId,
            location = dto.location,
            continent = Continent.valueOf(dto.continent),
            startDate = LocalDate.parse(dto.startDate),
            endDate = LocalDate.parse(dto.endDate),
            groupSize = dto.groupSize,
            itinerary = dto.itinerary.map { stopoverDTO ->
                Stopover(
                    location = stopoverDTO.location,
                    startDate = LocalDate.parse(stopoverDTO.startDate),
                    endDate = LocalDate.parse(stopoverDTO.endDate),
                    suggestedActivities = stopoverDTO.suggestedActivities.map {
                        Activity(it.name, it.description)
                    }.toSet(),
                    canExploreFreely = stopoverDTO.canExploreFreely
                )
            },
            activities = dto.activities.map { Activity(it.name, it.description) },
            price = dto.price,
            participants = dto.participantsIds.toMutableSet(),
            rejectedParticipants =dto.rejectedParticipantsIds.toMutableSet(),
            pendingParticipants = dto.pendingParticipantsIds.toMutableSet(),

        )
    }
}