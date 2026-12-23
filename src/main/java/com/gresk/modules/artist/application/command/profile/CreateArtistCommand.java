package com.gresk.modules.artist.application.command.profile;

import com.gresk.shared.domain.FileUpload;

import java.util.List;
import java.util.Set;

public record CreateArtistCommand(
        String        promoterId,
        String        name,
        String        origin,
        Set<String>   genres,
        FileUpload imageAssetId,
        String        bio,
        String        status,
        String        fee,
        String        followers,
        Set<String>   tags,
        String        contact,
        String        instagramUrl,
        String        spotifyUrl,
        // Vinculación opcional con Spotify (rellenados desde la búsqueda previa)
        String        spotifyArtistId,
        String        spotifyName,
        String        spotifyImageUrl,
        List<String>  spotifyGenres
) {}
