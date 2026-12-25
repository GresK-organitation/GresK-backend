package com.gresk.modules.discovery.domain.model.profile;

import com.gresk.shared.domain.id.ArtistId;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Lo que discovery sabe de un artista: tamaño, comunidad, GresK Score y próximo concierto. Hay uno por artista y se recalcula
 * entero; nunca se cambia un dato suelto, salvo el próximo concierto (a diario) y los datos de MusicBrainz (cada mes).
 *
 * @param spotifyPopularity {@code null} si no está en Spotify
 * @param nextConcert       {@code null} si no tiene ninguno
 * @param musicBrainz       {@code null} si aún no se ha encontrado
 * @param firstDiscoveredAt cuándo se dio de alta en GresK
 */
public record ArtistDiscoveryProfile(ArtistId artistId, SizeTier sizeTier, Integer spotifyPopularity, CommunitySignals community,
                                     int demand, BigDecimal greskScore, NextConcert nextConcert, MusicBrainzArtistInfo musicBrainz,
                                     Instant firstDiscoveredAt, Instant calculatedAt) {

    public ArtistDiscoveryProfile {
        Objects.requireNonNull(artistId);
        Objects.requireNonNull(sizeTier);
        Objects.requireNonNull(community);
        Objects.requireNonNull(greskScore);
        Objects.requireNonNull(firstDiscoveredAt);
        Objects.requireNonNull(calculatedAt);
    }

    /** El de un artista para el que todavía no ha corrido el job semanal. */
    public static ArtistDiscoveryProfile notCalculated(ArtistId artistId, Instant artistCreatedAt) {
        return new ArtistDiscoveryProfile(artistId, SizeTier.NO_SPOTIFY, null, new CommunitySignals(0, 0, 0), 0, BigDecimal.ZERO,
                null, null, artistCreatedAt, Instant.now());
    }

    /** Lo recalcula todo menos los datos de MusicBrainz, que se conservan. */
    public ArtistDiscoveryProfile recalculate(DiscoveryProfileSignals signals) {
        return new ArtistDiscoveryProfile(artistId, SizeTier.fromPopularity(signals.spotifyPopularity()), signals.spotifyPopularity(),
                signals.community(), signals.demand(), DiscoveryScoreFormulas.greskScore(signals), signals.nextConcert(), musicBrainz,
                firstDiscoveredAt, Instant.now());
    }

    /** @param concert {@code null} si ya no tiene ninguno */
    public ArtistDiscoveryProfile withNextConcert(NextConcert concert) {
        return new ArtistDiscoveryProfile(artistId, sizeTier, spotifyPopularity, community, demand, greskScore, concert, musicBrainz,
                firstDiscoveredAt, Instant.now());
    }

    public ArtistDiscoveryProfile withMusicBrainz(MusicBrainzArtistInfo info) {
        return new ArtistDiscoveryProfile(artistId, sizeTier, spotifyPopularity, community, demand, greskScore, nextConcert, info,
                firstDiscoveredAt, Instant.now());
    }
}
