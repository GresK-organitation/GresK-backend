package com.gresk.modules.artist.api;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.DoubleSupplier;

/** Lo que otros módulos necesitan de un artista. */
public interface ArtistApi {

    Optional<ArtistView> find(UUID artistId);

    /** Los que existan de esos, sin un orden concreto. */
    List<ArtistView> findAll(Collection<UUID> artistIds);

    /** Artistas cuyo nombre contiene el texto, sin distinguir mayúsculas; {@code limit} como mucho. */
    Set<UUID> findIdsByName(String text, int limit);

    /** Si el artista existe y lo ha dado de alta esa promotora. */
    boolean isOwnedBy(UUID artistId, UUID promoterId);

    /** Falla con 404 {@code ARTIST_NOT_FOUND} si no existe o es de otra promotora. */
    void requireOwned(UUID artistId, UUID promoterId);

    /** Suma un concierto a cada artista. Participa en la transacción de quien llama. */
    void countEvent(Collection<UUID> artistIds);

    /**
     * Cambia la nota media de un artista. Bloquea al artista y después pide la media, que así cuenta también las valoraciones que
     * otra transacción acabe de guardar. Participa en la transacción de quien llama.
     */
    void updateRating(UUID artistId, DoubleSupplier average);

    /** Los artistas de una promotora cuyo nombre contiene el texto, por orden alfabético. */
    List<OwnedArtistView> searchOwned(UUID promoterId, String text, int limit);
}
