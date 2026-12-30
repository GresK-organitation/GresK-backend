package com.gresk.modules.logistics.domain.model;

import com.gresk.modules.logistics.domain.model.valueobject.HotelStay;
import com.gresk.modules.logistics.domain.model.valueobject.ItinerarySegment;
import com.gresk.modules.logistics.domain.model.valueobject.PersonRef;
import com.gresk.modules.logistics.domain.model.valueobject.PersonType;
import com.gresk.modules.logistics.domain.model.valueobject.RoomAllotment;
import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import com.gresk.modules.logistics.domain.model.valueobject.RoomingPreference;
import com.gresk.modules.logistics.domain.model.valueobject.SegmentType;
import com.gresk.modules.logistics.domain.model.valueobject.TourDetails;
import com.gresk.modules.logistics.domain.model.valueobject.TourLeg;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;
import com.gresk.modules.logistics.domain.model.valueobject.TravelRole;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Giras y gente de ejemplo para los tests. */
public final class Trips {

    public static final LocalDate START = LocalDate.of(2027, 3, 1);
    public static final LocalDate END = LocalDate.of(2027, 3, 10);

    private Trips() {}

    public static TourDetails details() {
        return new TourDetails("Gira", START, END, "Nota");
    }

    public static Tour tour(UUID promoterId, TourLeg... legs) {
        return Tour.create(PromoterId.of(promoterId), ArtistId.of(UUID.randomUUID()), details(), List.of(legs));
    }

    public static TourLeg leg(UUID bookingId, int order, LocalDate date) {
        return new TourLeg(bookingId, order, date, "Sala escrita", "Girona");
    }

    public static TravelPartyMember member(String name) {
        return member(name, RoomingPreference.NONE);
    }

    public static TravelPartyMember member(String name, RoomingPreference preference) {
        return new TravelPartyMember(null, new PersonRef(PersonType.CREW, UUID.randomUUID()), name, TravelRole.OTHER, null, preference, true);
    }

    public static TravelPartyMember with(TravelPartyMember member, RoomingPreference preference) {
        return new TravelPartyMember(member.id(), member.person(), member.displayName(), member.role(), member.needs(), preference, member.active());
    }

    public static HotelStay stay() {
        return new HotelStay("Hotel", "Calle 1", START, START.plusDays(3));
    }

    public static RoomAllotment rooms(RoomType type, int quantity) {
        return new RoomAllotment(type, quantity, new Money(new BigDecimal("80.50"), "EUR"));
    }

    public static ItinerarySegment trip(Instant departure, Instant arrival, UUID... travelers) {
        return new ItinerarySegment(null, SegmentType.FLIGHT, departure, "Madrid", arrival, "Girona", "Iberia", "IB1", "ABC", null, null, null,
                Set.of(travelers));
    }
}
