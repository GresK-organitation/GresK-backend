package com.gresk.modules.event.api;

import com.gresk.shared.domain.MusicGenre;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Resumen de un evento. En un borrador puede faltar ({@code null}) todo menos el id, la promotora, el título, el estado, los
 * géneros, los artistas y las medias.
 *
 * @param price     el original, sin rebaja
 * @param ticketVatRate el IVA que lleva dentro el precio, en %
 * @param artistIds en el orden del cartel, cabeza primero
 */
public record EventView(UUID id, UUID promoterId, String title, String description, Status status, Instant date,
                        Set<MusicGenre> genres, BigDecimal price, String currency, BigDecimal ticketVatRate, Integer totalCapacity,
                        int soldPercentage, Venue venue, String coverAssetId, List<UUID> artistIds, Ratings ratings) {

    public enum Status { DRAFT, PUBLISHED, SOLD_OUT, FINISHED, CANCELLED }

    /**
     * La sala tal como estaba al elegirla.
     *
     * @param id {@code null} en los conciertos anteriores al catálogo de salas
     */
    public record Venue(UUID id, String name, String city) {}

    /** Medias de las valoraciones verificadas; todo a cero si no hay ninguna. */
    public record Ratings(int count, double overall, double artist, double sound, double ambience, double venue, double setlist) {}

    /** {@code null} si no tiene sala. */
    public String venueName() {
        return venue != null ? venue.name() : null;
    }

    /** {@code null} si no tiene sala. */
    public String city() {
        return venue != null ? venue.city() : null;
    }

    /** Los géneros en una línea, por orden alfabético; {@code null} si no tiene. */
    public String genresText() {
        return genres.isEmpty() ? null : genres.stream().map(Enum::name).sorted().collect(Collectors.joining(", "));
    }

    /** Ya no se puede vender ninguna entrada más: ha empezado, ha terminado o se ha cancelado. */
    public boolean isSaleOver(Instant now) {
        return status == Status.CANCELLED || status == Status.FINISHED || hasStarted(now);
    }

    /** Si el concierto ya ha empezado y no se canceló. */
    public boolean hasStarted(Instant now) {
        return status != Status.CANCELLED && date != null && !date.isAfter(now);
    }
}
