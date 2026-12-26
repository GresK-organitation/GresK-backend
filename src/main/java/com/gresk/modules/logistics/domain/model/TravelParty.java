package com.gresk.modules.logistics.domain.model;

import com.gresk.modules.logistics.domain.exception.InvalidTravelPartyException;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Getter;

import java.time.Instant;
import java.time.Period;
import java.util.List;

/** Quién va de gira: músicos y equipo. Cada gira tiene uno. */
@Getter
public final class TravelParty {

    /** Cuánto se guardan las necesidades de cada persona al acabar la gira: pueden ser datos de salud. */
    public static final Period NEEDS_RETENTION = Period.ofDays(30);

    private final TravelPartyId id;
    private final TourId tourId;
    private final PromoterId promoterId;
    private List<TravelPartyMember> members;
    private final Instant createdAt;
    private Instant updatedAt;

    private TravelParty(TravelPartyId id, TourId tourId, PromoterId promoterId, List<TravelPartyMember> members, Instant createdAt,
                        Instant updatedAt) {
        this.id = id;
        this.tourId = tourId;
        this.promoterId = promoterId;
        this.members = List.copyOf(members);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static TravelParty create(Tour tour) {
        Instant now = Instant.now();
        return new TravelParty(TravelPartyId.generate(), tour.getId(), tour.getPromoterId(), List.of(), now, now);
    }

    public static TravelParty reconstitute(TravelPartyId id, TourId tourId, PromoterId promoterId, List<TravelPartyMember> members,
                                           Instant createdAt, Instant updatedAt) {
        return new TravelParty(id, tourId, promoterId, members, createdAt, updatedAt);
    }

    /** Sustituye a todo el grupo. Quien conserva su id sigue en sus viajes y en su habitación. */
    public void replaceMembers(List<TravelPartyMember> changed) {
        if (changed.stream().map(TravelPartyMember::person).distinct().count() != changed.size()
                || changed.stream().map(TravelPartyMember::id).distinct().count() != changed.size()) {
            throw new InvalidTravelPartyException("Una persona no puede estar dos veces en el mismo grupo de viaje");
        }
        members = List.copyOf(changed);
        updatedAt = Instant.now();
    }

    public List<TravelPartyMember> getActiveMembers() {
        return members.stream().filter(TravelPartyMember::active).toList();
    }
}
