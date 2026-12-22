package com.gresk.modules.user.domain.port.out;

import java.util.Set;
import java.util.UUID;

/** Artistas de GresK que un fan ya ha visto recomendados hace poco, para no repetirlos. */
public interface ShownArtistsPort {

    Set<String> getShownIds(UUID userId);

    void markShown(UUID userId, Set<String> spotifyArtistIds);
}
