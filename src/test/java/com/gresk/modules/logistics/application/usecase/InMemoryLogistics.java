package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.modules.logistics.domain.model.CrewMemberId;
import com.gresk.modules.logistics.domain.model.Itinerary;
import com.gresk.modules.logistics.domain.model.ItineraryId;
import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.RoomingListId;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TourId;
import com.gresk.modules.logistics.domain.model.TourStatus;
import com.gresk.modules.logistics.domain.model.TravelParty;
import com.gresk.modules.logistics.domain.model.TravelPartyId;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;
import com.gresk.modules.logistics.domain.port.out.CrewMemberRepository;
import com.gresk.modules.logistics.domain.port.out.ItineraryRepository;
import com.gresk.modules.logistics.domain.port.out.RoomingListRepository;
import com.gresk.modules.logistics.domain.port.out.TourRepository;
import com.gresk.modules.logistics.domain.port.out.TravelPartyRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/** Los puertos de persistencia del módulo, en memoria. */
class InMemoryLogistics {

    final Map<TourId, Tour> savedTours = new LinkedHashMap<>();
    final Map<TravelPartyId, TravelParty> savedParties = new LinkedHashMap<>();
    final Map<ItineraryId, Itinerary> savedItineraries = new LinkedHashMap<>();
    final Map<RoomingListId, RoomingList> savedLists = new LinkedHashMap<>();
    final Map<CrewMemberId, CrewMember> savedCrew = new LinkedHashMap<>();

    final TourRepository tours = new TourRepository() {
        @Override
        public Tour save(Tour tour) {
            savedTours.put(tour.getId(), tour);
            return tour;
        }

        @Override
        public Optional<Tour> findById(TourId id, PromoterId promoterId) {
            return Optional.ofNullable(savedTours.get(id)).filter(tour -> tour.getPromoterId().equals(promoterId));
        }

        @Override
        public PageResult<Tour> findPage(PromoterId promoterId, TourStatus status, PageQuery page) {
            return pageOf(savedTours.values(), tour -> tour.getPromoterId().equals(promoterId) && (status == null || tour.getStatus() == status), page);
        }
    };

    final TravelPartyRepository travelParties = new TravelPartyRepository() {
        @Override
        public TravelParty save(TravelParty travelParty) {
            savedParties.put(travelParty.getId(), travelParty);
            return travelParty;
        }

        @Override
        public Optional<TravelParty> findById(TravelPartyId id, PromoterId promoterId) {
            return Optional.ofNullable(savedParties.get(id)).filter(party -> party.getPromoterId().equals(promoterId));
        }

        @Override
        public Optional<TravelParty> findByTour(TourId tourId, PromoterId promoterId) {
            return savedParties.values().stream().filter(party -> party.getTourId().equals(tourId) && party.getPromoterId().equals(promoterId)).findFirst();
        }

        @Override
        public int deleteNeedsOfToursEndedBy(LocalDate date) {
            int deleted = 0;
            for (TravelParty party : savedParties.values()) {
                if (savedTours.get(party.getTourId()).getDetails().endDate().isAfter(date)) continue;
                deleted += party.getMembers().stream().mapToInt(member -> member.needs().size()).sum();
                party.replaceMembers(party.getMembers().stream().map(member -> new TravelPartyMember(member.id(), member.person(), member.displayName(),
                        member.role(), null, member.roomingPreference(), member.active())).toList());
            }
            return deleted;
        }
    };

    final ItineraryRepository itineraries = new ItineraryRepository() {
        @Override
        public Itinerary save(Itinerary itinerary) {
            savedItineraries.put(itinerary.getId(), itinerary);
            return itinerary;
        }

        @Override
        public Optional<Itinerary> findById(ItineraryId id, PromoterId promoterId) {
            return Optional.ofNullable(savedItineraries.get(id)).filter(itinerary -> itinerary.getPromoterId().equals(promoterId));
        }

        @Override
        public Optional<Itinerary> findByTour(TourId tourId, PromoterId promoterId) {
            return savedItineraries.values().stream()
                    .filter(itinerary -> itinerary.getTourId().equals(tourId) && itinerary.getPromoterId().equals(promoterId)).findFirst();
        }
    };

    final RoomingListRepository roomingLists = new RoomingListRepository() {
        @Override
        public RoomingList save(RoomingList roomingList) {
            savedLists.put(roomingList.getId(), roomingList);
            return roomingList;
        }

        @Override
        public Optional<RoomingList> findById(RoomingListId id, PromoterId promoterId) {
            return Optional.ofNullable(savedLists.get(id)).filter(list -> list.getPromoterId().equals(promoterId));
        }

        @Override
        public PageResult<RoomingList> findPageByTour(TourId tourId, PromoterId promoterId, PageQuery page) {
            return pageOf(findByTour(tourId, promoterId), list -> true, page);
        }

        @Override
        public List<RoomingList> findByTour(TourId tourId, PromoterId promoterId) {
            return savedLists.values().stream().filter(list -> list.getTourId().equals(tourId) && list.getPromoterId().equals(promoterId)).toList();
        }
    };

    final CrewMemberRepository crew = new CrewMemberRepository() {
        @Override
        public CrewMember save(CrewMember crewMember) {
            savedCrew.put(crewMember.getId(), crewMember);
            return crewMember;
        }

        @Override
        public Optional<CrewMember> findById(CrewMemberId id, PromoterId promoterId) {
            return Optional.ofNullable(savedCrew.get(id)).filter(member -> member.getPromoterId().equals(promoterId));
        }

        @Override
        public List<CrewMember> findAllById(Collection<CrewMemberId> ids, PromoterId promoterId) {
            return ids.stream().map(id -> findById(id, promoterId)).flatMap(Optional::stream).toList();
        }

        @Override
        public PageResult<CrewMember> findPage(PromoterId promoterId, boolean activeOnly, PageQuery page) {
            return pageOf(savedCrew.values(), member -> member.getPromoterId().equals(promoterId) && (!activeOnly || member.isActive()), page);
        }
    };

    final LogisticsLookups lookups = new LogisticsLookups(tours, travelParties, itineraries, roomingLists, crew);

    private static <T> PageResult<T> pageOf(Collection<T> all, Predicate<T> filter, PageQuery page) {
        List<T> found = all.stream().filter(filter).toList();
        return new PageResult<>(found.stream().skip(page.offset()).limit(page.size()).toList(), page, found.size());
    }
}
