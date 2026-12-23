package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.application.port.in.profile.SearchSpotifyArtistsUseCase;
import com.gresk.modules.artist.domain.model.profile.SpotifyArtistSuggestion;
import com.gresk.modules.artist.domain.port.out.profile.SpotifyArtistSearchPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchSpotifyArtistsService implements SearchSpotifyArtistsUseCase {

    private static final int MAX_RESULTS = 5;

    private final SpotifyArtistSearchPort spotify;

    @Override
    public List<SpotifyArtistSuggestion> execute(String name) {
        return spotify.searchByName(name.trim(), MAX_RESULTS);
    }
}
