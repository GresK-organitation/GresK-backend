package com.gresk.modules.logistics.domain.model;

import com.gresk.modules.logistics.domain.exception.InvalidTourException;
import com.gresk.modules.logistics.domain.model.valueobject.EmergencyContact;
import com.gresk.modules.logistics.domain.model.valueobject.PointOfInterest;
import com.gresk.modules.logistics.domain.model.valueobject.TourDetails;
import com.gresk.modules.logistics.domain.model.valueobject.TourLeg;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Getter;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

/** Una gira de un artista: sus fechas, a quién llamar y qué hay cerca. El grupo de viaje, los trayectos y los hoteles van aparte. */
@Getter
public final class Tour {

    private final TourId id;
    private final PromoterId promoterId;
    private final ArtistId artistId;
    private TourDetails details;
    private TourStatus status;
    /** Por su orden en la gira. */
    private List<TourLeg> legs;
    private List<EmergencyContact> emergencyContacts;
    private List<PointOfInterest> pointsOfInterest;
    private final Instant createdAt;
    private Instant updatedAt;

    private Tour(TourId id, PromoterId promoterId, ArtistId artistId, TourDetails details, TourStatus status, List<TourLeg> legs,
                 List<EmergencyContact> emergencyContacts, List<PointOfInterest> pointsOfInterest, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.promoterId = promoterId;
        this.artistId = artistId;
        this.details = details;
        this.status = status;
        this.legs = inOrder(legs);
        this.emergencyContacts = List.copyOf(emergencyContacts);
        this.pointsOfInterest = List.copyOf(pointsOfInterest);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Tour create(PromoterId promoterId, ArtistId artistId, TourDetails details, List<TourLeg> legs) {
        Instant now = Instant.now();
        return new Tour(TourId.generate(), promoterId, artistId, details, TourStatus.PLANNED, legs, List.of(), List.of(), now, now);
    }

    public static Tour reconstitute(TourId id, PromoterId promoterId, ArtistId artistId, TourDetails details, TourStatus status,
                                    List<TourLeg> legs, List<EmergencyContact> emergencyContacts, List<PointOfInterest> pointsOfInterest,
                                    Instant createdAt, Instant updatedAt) {
        return new Tour(id, promoterId, artistId, details, status, legs, emergencyContacts, pointsOfInterest, createdAt, updatedAt);
    }

    public void updateDetails(TourDetails changed) {
        if (status.isClosed()) throw new InvalidTourException("Esta gira ya está cerrada y no se puede editar");
        details = changed;
        touch();
    }

    public void replaceLegs(List<TourLeg> changed) {
        legs = inOrder(changed);
        touch();
    }

    public void replaceReferenceData(List<EmergencyContact> contacts, List<PointOfInterest> places) {
        emergencyContacts = List.copyOf(contacts);
        pointsOfInterest = List.copyOf(places);
        touch();
    }

    /** @param reason por qué se cancela, que se añade a las notas; {@code null} o de otro cambio, no se usa */
    public void changeStatus(TourStatus target, String reason) {
        if (!status.canBecome(target)) throw new InvalidTourException("Una gira en estado " + status + " no puede pasar a " + target);
        status = target;
        if (target == TourStatus.CANCELLED) details = details.withNote(reason);
        touch();
    }

    private static List<TourLeg> inOrder(List<TourLeg> legs) {
        return legs.stream().sorted(Comparator.comparingInt(TourLeg::sequenceOrder)).toList();
    }

    private void touch() {
        updatedAt = Instant.now();
    }
}
