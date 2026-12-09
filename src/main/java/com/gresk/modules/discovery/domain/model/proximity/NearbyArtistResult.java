package com.gresk.modules.discovery.domain.model.proximity;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.SizeTier;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Una fila del radar de proximidad: un artista con un evento en vivo dentro del radio de
 * búsqueda, con su distancia real y la canción a la que se vincula la tarjeta. No es un
 * agregado persistente — es el resultado de {@code SearchNearbyArtistsUseCase}, mismo
 * criterio que {@code DiscoveryArtistSummary} (DTO de lectura, no entidad de dominio).
 */
public final class NearbyArtistResult {

    private final ArtistId artistId;
    private final String artistName;
    private final String imageAssetId;
    private final SizeTier sizeTier;
    private final String eventId;
    private final String eventTitle;
    private final String venueName;
    private final Instant eventDate;
    private final BigDecimal price;
    private final int distanceMeters;
    private final LinkedTrack linkedTrack;

    private NearbyArtistResult(ArtistId artistId, String artistName, String imageAssetId, SizeTier sizeTier,
                                String eventId, String eventTitle, String venueName, Instant eventDate,
                                BigDecimal price, int distanceMeters, LinkedTrack linkedTrack) {
        this.artistId = Objects.requireNonNull(artistId, "artistId is required");
        this.artistName = Objects.requireNonNull(artistName, "artistName is required");
        this.imageAssetId = imageAssetId;
        this.sizeTier = Objects.requireNonNull(sizeTier, "sizeTier is required");
        this.eventId = Objects.requireNonNull(eventId, "eventId is required");
        this.eventTitle = Objects.requireNonNull(eventTitle, "eventTitle is required");
        this.venueName = Objects.requireNonNull(venueName, "venueName is required");
        this.eventDate = Objects.requireNonNull(eventDate, "eventDate is required");
        this.price = price;
        this.distanceMeters = distanceMeters;
        this.linkedTrack = Objects.requireNonNull(linkedTrack, "linkedTrack is required");
    }

    public static NearbyArtistResult of(ArtistId artistId, String artistName, String imageAssetId, SizeTier sizeTier,
                                         String eventId, String eventTitle, String venueName, Instant eventDate,
                                         BigDecimal price, int distanceMeters, LinkedTrack linkedTrack) {
        return new NearbyArtistResult(artistId, artistName, imageAssetId, sizeTier, eventId, eventTitle, venueName,
                eventDate, price, distanceMeters, linkedTrack);
    }

    public ArtistId getArtistId() { return artistId; }
    public String getArtistName() { return artistName; }
    public String getImageAssetId() { return imageAssetId; }
    public SizeTier getSizeTier() { return sizeTier; }
    public String getEventId() { return eventId; }
    public String getEventTitle() { return eventTitle; }
    public String getVenueName() { return venueName; }
    public Instant getEventDate() { return eventDate; }
    public BigDecimal getPrice() { return price; }
    public int getDistanceMeters() { return distanceMeters; }
    public LinkedTrack getLinkedTrack() { return linkedTrack; }
}
