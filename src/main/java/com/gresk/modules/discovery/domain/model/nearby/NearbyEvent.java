package com.gresk.modules.discovery.domain.model.nearby;

import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.shared.domain.id.ArtistId;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Un artista de un concierto cercano.
 *
 * @param price           el actual, con el descuento si lo hay
 * @param spotifyArtistId {@code null} si no está vinculado a Spotify
 */
public record NearbyEvent(UUID eventId, String eventTitle, String venueName, Instant eventDate, BigDecimal price, ArtistId artistId,
                          String artistName, String imageAssetId, SizeTier sizeTier, String spotifyArtistId, int distanceMeters) {}
