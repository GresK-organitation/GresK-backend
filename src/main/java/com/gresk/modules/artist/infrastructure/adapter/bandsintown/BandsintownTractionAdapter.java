package com.gresk.modules.artist.infrastructure.adapter.bandsintown;

import com.gresk.modules.artist.domain.model.metrics.ArtistTractionReading;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistTractionPort;
import com.gresk.modules.artist.infrastructure.web.dto.profile.ArtistResponse;
import com.gresk.shared.infrastructure.bandsintown.BandsintownClient;
import com.gresk.shared.infrastructure.bandsintown.BandsintownDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class BandsintownTractionAdapter implements ArtistTractionPort {

    private final BandsintownClient bandsintown;

    @Override
    public Optional<ArtistTractionReading> fetchTraction(String artistName) {
        try {
            BandsintownDto.ArtistResponse response = bandsintown.getArtist(artistName);
            return Optional.of(new ArtistTractionReading(
                    parseIntOrNull(response.tracker_count()),
                    parseIntOrNull(response.upcoming_event_count())
            ));
        } catch (Exception e) {
            log.warn("Bandsintown lookup failed for artist '{}': {}", artistName, e.getMessage());
            return Optional.empty();
        }
    }

    private Integer parseIntOrNull(String value) {
        try {
            return value != null ? Integer.parseInt(value) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
