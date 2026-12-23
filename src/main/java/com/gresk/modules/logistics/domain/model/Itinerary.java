package com.gresk.modules.logistics.domain.model;

import com.gresk.modules.logistics.domain.exception.InvalidItineraryException;
import com.gresk.modules.logistics.domain.model.valueobject.ItinerarySegment;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Getter;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

/** Los trayectos de una gira. Cada gira tiene uno. */
@Getter
public final class Itinerary {

    private final ItineraryId id;
    private final TourId tourId;
    private final PromoterId promoterId;
    /** Por hora de salida. */
    private List<ItinerarySegment> segments;
    private final Instant createdAt;
    private Instant updatedAt;

    private Itinerary(ItineraryId id, TourId tourId, PromoterId promoterId, List<ItinerarySegment> segments, Instant createdAt,
                      Instant updatedAt) {
        this.id = id;
        this.tourId = tourId;
        this.promoterId = promoterId;
        this.segments = inOrder(segments);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Itinerary create(Tour tour) {
        Instant now = Instant.now();
        return new Itinerary(ItineraryId.generate(), tour.getId(), tour.getPromoterId(), List.of(), now, now);
    }

    public static Itinerary reconstitute(ItineraryId id, TourId tourId, PromoterId promoterId, List<ItinerarySegment> segments,
                                         Instant createdAt, Instant updatedAt) {
        return new Itinerary(id, tourId, promoterId, segments, createdAt, updatedAt);
    }

    public void replaceSegments(List<ItinerarySegment> changed) {
        if (changed.stream().map(ItinerarySegment::id).distinct().count() != changed.size()) {
            throw new InvalidItineraryException("Hay un trayecto repetido");
        }
        segments = inOrder(changed);
        updatedAt = Instant.now();
    }

    private static List<ItinerarySegment> inOrder(List<ItinerarySegment> segments) {
        return segments.stream().sorted(Comparator.comparing(ItinerarySegment::departureAt)).toList();
    }
}
