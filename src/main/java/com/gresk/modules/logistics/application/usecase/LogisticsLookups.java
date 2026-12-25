package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.domain.exception.CrewMemberNotFoundException;
import com.gresk.modules.logistics.domain.exception.ItineraryNotFoundException;
import com.gresk.modules.logistics.domain.exception.RoomingListNotFoundException;
import com.gresk.modules.logistics.domain.exception.TourNotFoundException;
import com.gresk.modules.logistics.domain.exception.TravelPartyNotFoundException;
import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.modules.logistics.domain.model.CrewMemberId;
import com.gresk.modules.logistics.domain.model.Itinerary;
import com.gresk.modules.logistics.domain.model.ItineraryId;
import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.RoomingListId;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TourId;
import com.gresk.modules.logistics.domain.model.TravelParty;
import com.gresk.modules.logistics.domain.model.TravelPartyId;
import com.gresk.modules.logistics.domain.port.out.CrewMemberRepository;
import com.gresk.modules.logistics.domain.port.out.ItineraryRepository;
import com.gresk.modules.logistics.domain.port.out.RoomingListRepository;
import com.gresk.modules.logistics.domain.port.out.TourRepository;
import com.gresk.modules.logistics.domain.port.out.TravelPartyRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Busca lo que es de una promotora. Lo de otra, como si no existiera. */
@Component
@RequiredArgsConstructor
class LogisticsLookups {

    private final TourRepository tours;
    private final TravelPartyRepository travelParties;
    private final ItineraryRepository itineraries;
    private final RoomingListRepository roomingLists;
    private final CrewMemberRepository crew;

    Tour tour(UUID id, UUID promoterId) {
        return tours.findById(new TourId(id), PromoterId.of(promoterId)).orElseThrow(() -> new TourNotFoundException(id));
    }

    TravelParty travelParty(UUID id, UUID promoterId) {
        return travelParties.findById(new TravelPartyId(id), PromoterId.of(promoterId)).orElseThrow(() -> new TravelPartyNotFoundException(id));
    }

    TravelParty travelPartyOf(UUID tourId, UUID promoterId) {
        return travelParties.findByTour(new TourId(tourId), PromoterId.of(promoterId)).orElseThrow(() -> new TravelPartyNotFoundException(tourId));
    }

    Itinerary itinerary(UUID id, UUID promoterId) {
        return itineraries.findById(new ItineraryId(id), PromoterId.of(promoterId)).orElseThrow(() -> new ItineraryNotFoundException(id));
    }

    Itinerary itineraryOf(UUID tourId, UUID promoterId) {
        return itineraries.findByTour(new TourId(tourId), PromoterId.of(promoterId)).orElseThrow(() -> new ItineraryNotFoundException(tourId));
    }

    RoomingList roomingList(UUID id, UUID promoterId) {
        return roomingLists.findById(new RoomingListId(id), PromoterId.of(promoterId)).orElseThrow(() -> new RoomingListNotFoundException(id));
    }

    CrewMember crewMember(UUID id, UUID promoterId) {
        return crew.findById(new CrewMemberId(id), PromoterId.of(promoterId)).orElseThrow(() -> new CrewMemberNotFoundException(id));
    }
}
