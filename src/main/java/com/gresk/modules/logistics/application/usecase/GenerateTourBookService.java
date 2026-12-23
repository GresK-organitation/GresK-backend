package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.artist.api.ArtistTeamApi;
import com.gresk.modules.artist.api.BandMemberView;
import com.gresk.modules.booking.api.BookingApi;
import com.gresk.modules.booking.api.BookingView;
import com.gresk.modules.logistics.application.port.in.GenerateTourBookUseCase;
import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.modules.logistics.domain.model.CrewMemberId;
import com.gresk.modules.logistics.domain.model.Itinerary;
import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TourBook;
import com.gresk.modules.logistics.domain.model.TravelParty;
import com.gresk.modules.logistics.domain.model.valueobject.HotelStay;
import com.gresk.modules.logistics.domain.model.valueobject.PersonRef;
import com.gresk.modules.logistics.domain.model.valueobject.PersonType;
import com.gresk.modules.logistics.domain.model.valueobject.TourLeg;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;
import com.gresk.modules.logistics.domain.port.out.CrewMemberRepository;
import com.gresk.modules.logistics.domain.port.out.ItineraryRepository;
import com.gresk.modules.logistics.domain.port.out.RoomingListRepository;
import com.gresk.modules.logistics.domain.port.out.TravelPartyRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GenerateTourBookService implements GenerateTourBookUseCase {

    private final LogisticsLookups lookups;
    private final TravelPartyRepository travelParties;
    private final ItineraryRepository itineraries;
    private final RoomingListRepository roomingLists;
    private final CrewMemberRepository crew;
    private final BookingApi bookings;
    private final ArtistTeamApi artistTeams;

    @Override
    public TourBook execute(UUID tourId, UUID promoterId) {
        Tour tour = lookups.tour(tourId, promoterId);
        PromoterId promoter = tour.getPromoterId();
        List<TravelPartyMember> travelers = travelParties.findByTour(tour.getId(), promoter).map(TravelParty::getActiveMembers).orElse(List.of());
        Map<UUID, String> names = travelers.stream().collect(Collectors.toMap(TravelPartyMember::id, TravelPartyMember::displayName));
        List<TourBook.Transport> transport = itineraries.findByTour(tour.getId(), promoter).map(Itinerary::getSegments).orElse(List.of()).stream()
                .map(segment -> new TourBook.Transport(segment, segment.travelerIds().stream()
                        .map(id -> names.getOrDefault(id, id.toString())).sorted().toList()))
                .toList();
        List<HotelStay> stays = roomingLists.findByTour(tour.getId(), promoter).stream().map(RoomingList::getStay).toList();
        Map<UUID, BookingView> dates = bookings.findAll(tour.getLegs().stream().map(TourLeg::bookingId).collect(Collectors.toSet()), promoterId)
                .stream().collect(Collectors.toMap(BookingView::id, Function.identity()));
        List<TourBook.Day> days = tour.getLegs().stream().map(leg -> day(leg, dates.get(leg.bookingId()), transport, stays)).toList();
        return new TourBook(tour, documentAlerts(travelers, promoter, tour.getDetails().endDate()), days);
    }

    /** @param booking {@code null} si no existe o es de otra promotora: entonces vale lo que se escribió en la gira */
    private static TourBook.Day day(TourLeg leg, BookingView booking, List<TourBook.Transport> transport, List<HotelStay> stays) {
        List<TourBook.ScheduleLine> schedule = booking == null ? List.of() : booking.daySheet().stream()
                .map(line -> new TourBook.ScheduleLine(line.time(), line.type(), line.label(), line.notes())).toList();
        return new TourBook.Day(leg.showDate(), booking == null ? leg.venueName() : booking.venueName(),
                booking == null ? leg.venueCity() : booking.venueCity(), schedule,
                transport.stream().filter(trip -> trip.segment().isOn(leg.showDate())).toList(),
                stays.stream().filter(stay -> stay.coversNightOf(leg.showDate())).findFirst().orElse(null));
    }

    private List<TourBook.DocumentAlert> documentAlerts(List<TravelPartyMember> travelers, PromoterId promoter, LocalDate tourEnd) {
        Map<PersonRef, List<IdentityDocument>> documents = new HashMap<>();
        for (BandMemberView musician : artistTeams.findBandMembers(personIds(travelers, PersonType.BAND_MEMBER), promoter.value())) {
            documents.put(new PersonRef(PersonType.BAND_MEMBER, musician.id()), musician.documents());
        }
        for (CrewMember member : crew.findAllById(personIds(travelers, PersonType.CREW).stream().map(CrewMemberId::new).toList(), promoter)) {
            documents.put(new PersonRef(PersonType.CREW, member.getId().value()), member.getDocuments());
        }
        return travelers.stream().flatMap(traveler -> documents.getOrDefault(traveler.person(), List.of()).stream()
                .filter(document -> document.expiryDate() != null && !document.expiryDate().isAfter(tourEnd))
                .map(document -> new TourBook.DocumentAlert(traveler.displayName(), document.type(), document.expiryDate()))).toList();
    }

    private static Set<UUID> personIds(List<TravelPartyMember> travelers, PersonType type) {
        return travelers.stream().map(TravelPartyMember::person).filter(person -> person.type() == type).map(PersonRef::personId)
                .collect(Collectors.toSet());
    }
}
