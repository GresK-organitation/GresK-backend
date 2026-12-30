package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.api.EventView;
import com.gresk.modules.event.api.UpcomingEventView;
import com.gresk.modules.event.domain.model.Capacity;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventRatingStats;
import com.gresk.modules.event.domain.model.Price;
import com.gresk.modules.event.domain.model.VenueSnapshot;

/** Traduce el agregado a los datos que ven otros módulos. */
final class EventViews {

    private EventViews() {}

    static EventView toView(Event event) {
        Price price = event.getPrice();
        Capacity capacity = event.getCapacity();
        VenueSnapshot venue = event.getVenue();
        EventRatingStats ratings = event.getRatingStats();
        return new EventView(event.getId().value(), event.getPromoterId().value(), event.getTitle(), event.getDescription(),
                EventView.Status.valueOf(event.getStatus().name()), event.getEventDate(), event.getGenres(),
                price != null ? price.amount() : null, price != null ? price.currency() : null, event.getTicketVatRate(),
                capacity != null ? capacity.total() : null, capacity != null ? capacity.soldPercentage() : 0,
                venue != null ? new EventView.Venue(venue.venueId() != null ? venue.venueId().value() : null, venue.venueName(), venue.city()) : null,
                coverOf(event), event.getArtistIds(),
                new EventView.Ratings(ratings.reviewCount(), ratings.avgOverallRating(), ratings.avgArtistRating(),
                        ratings.avgSoundRating(), ratings.avgAmbienceRating(), ratings.avgVenueRating(), ratings.avgSetlistRating()));
    }

    static UpcomingEventView toUpcoming(Event event) {
        VenueSnapshot venue = event.getVenue();
        return new UpcomingEventView(event.getId().value(), event.getTitle(), venue != null ? venue.venueName() : null,
                venue != null ? venue.city() : null, event.getEventDate(), coverOf(event), event.getGenres(),
                event.effectivePrice() != null ? event.effectivePrice().amount() : null);
    }

    private static String coverOf(Event event) {
        return event.getCoverImage() != null ? event.getCoverImage().value() : null;
    }
}
