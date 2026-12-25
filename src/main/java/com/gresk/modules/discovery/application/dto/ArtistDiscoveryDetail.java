package com.gresk.modules.discovery.application.dto;

import com.gresk.modules.artist.api.ArtistProfileView;
import com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfile;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.review.api.ArtistRatingsView;
import com.gresk.modules.review.api.EventRatingView;

import java.util.List;

/**
 * La ficha de un artista, con lo que sabe cada módulo de él.
 *
 * @param nextEvent {@code null} si no tiene ninguno
 */
public record ArtistDiscoveryDetail(ArtistProfileView artist, ArtistDiscoveryProfile profile, EventView nextEvent,
                                    ArtistRatingsView ratings, List<PastConcert> pastConcerts) {

    /** @param rating {@code null} si nadie lo ha valorado */
    public record PastConcert(EventView event, EventRatingView rating) {}
}
