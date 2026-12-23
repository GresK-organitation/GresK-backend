package com.gresk.modules.artist.infrastructure.adapter.bandsintown;

import com.gresk.modules.artist.domain.model.metrics.ArtistTractionReading;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistTractionPort;
import com.gresk.shared.infrastructure.bandsintown.BandsintownClient;
import com.gresk.shared.infrastructure.bandsintown.BandsintownDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class BandsintownTractionAdapter implements ArtistTractionPort {

    private final BandsintownClient bandsintown;

    @Override
    public Optional<ArtistTractionReading> fetchTraction(String artistName) {
        try {
            BandsintownDto.ArtistResponse artist = bandsintown.getArtist(artistName);
            return Optional.of(new ArtistTractionReading(number(artist.tracker_count()), number(artist.upcoming_event_count())));
        } catch (RuntimeException e) {   // no lo conoce, la red falla o el circuito está abierto: hoy no se mide
            log.warn("Bandsintown lookup failed: {}", e.toString());
            return Optional.empty();
        }
    }

    private static Integer number(String value) {
        return value == null || !value.matches("\\d{1,9}") ? null : Integer.valueOf(value);
    }
}
