package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.shared.domain.id.ArtistId;

/** Dónde se guardan los ficheros del EPK. */
final class EpkFolders {

    private EpkFolders() {}

    static String of(ArtistId artistId) {
        return "artists/epk/" + artistId.value();
    }
}
