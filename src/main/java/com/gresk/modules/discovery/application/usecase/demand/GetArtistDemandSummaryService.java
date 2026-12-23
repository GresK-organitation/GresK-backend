package com.gresk.modules.discovery.application.usecase.demand;

import com.gresk.modules.discovery.application.port.in.demand.GetArtistDemandSummaryUseCase;
import com.gresk.modules.discovery.application.dto.ArtistDemandSummary;
import com.gresk.modules.discovery.domain.model.demand.CityDemandTally;
import com.gresk.modules.discovery.domain.model.demand.DemandVotePolicy;
import com.gresk.modules.discovery.domain.port.out.CityResolverPort;
import com.gresk.modules.discovery.domain.port.out.DemandHeatmapQueryPort;
import com.gresk.modules.discovery.domain.port.out.DemandSignalRepository;
import com.gresk.modules.discovery.domain.port.out.UserProfilePort;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.CitySlug;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Resumen de demanda de un artista, incluyendo cómo se posiciona la ciudad del usuario que consulta. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistDemandSummaryService implements GetArtistDemandSummaryUseCase {

    private static final int MAX_CITIES_FOR_RANKING = 1000;

    private final DemandSignalRepository demandSignalRepository;
    private final UserProfilePort userProfilePort;
    private final CityResolverPort cityResolverPort;
    private final DemandHeatmapQueryPort demandHeatmapQueryPort;
    private final DemandVotePolicy demandVotePolicy;

    /** Resumen público, sin contexto de usuario — {@code myCity*}/{@code demandedByMe} quedan vacíos. */
    @Override
    public ArtistDemandSummary execute(ArtistId artistId) {
        long totalActive = demandSignalRepository.countActiveByArtist(artistId);
        return new ArtistDemandSummary(artistId.toString(), totalActive, null, null, null, false);
    }

    @Override
    public ArtistDemandSummary execute(ArtistId artistId, UserId userId) {
        long totalActive = demandSignalRepository.countActiveByArtist(artistId);
        boolean demandedByMe = demandSignalRepository.existsActiveByArtistAndUser(artistId, userId);

        Optional<CitySlug> myCitySlug = resolveMyCitySlug(userId);
        if (myCitySlug.isEmpty()) {
            return new ArtistDemandSummary(artistId.toString(), totalActive, null, null, null, demandedByMe);
        }

        long myCityActiveCount = demandSignalRepository.countActiveByArtistAndCity(artistId, myCitySlug.get());

        Instant since = Instant.now().minus(demandVotePolicy.heatmapWindowDays(), java.time.temporal.ChronoUnit.DAYS);
        List<CityDemandTally> tallies =
                demandHeatmapQueryPort.aggregateByCity(artistId, since, 0, MAX_CITIES_FOR_RANKING);

        Integer myCityRank = rankOf(tallies, myCitySlug.get());

        return new ArtistDemandSummary(artistId.toString(), totalActive, myCitySlug.get().value(), myCityActiveCount,
                myCityRank, demandedByMe);
    }

    private Optional<CitySlug> resolveMyCitySlug(UserId userId) {
        return userProfilePort.findLocationByUserId(userId)
                .flatMap(location -> {
                    try {
                        return cityResolverPort.resolve(location.city())
                                .map(geoCity -> geoCity.slug())
                                .or(() -> Optional.of(CitySlug.fromRaw(location.city())));
                    } catch (IllegalArgumentException e) {
                        return Optional.empty();
                    }
                });
    }

    private Integer rankOf(List<CityDemandTally> tallies, CitySlug citySlug) {
        List<CityDemandTally> sorted = tallies.stream()
                .sorted((a, b) -> Long.compare(b.activeCount(), a.activeCount()))
                .toList();
        for (int i = 0; i < sorted.size(); i++) {
            if (sorted.get(i).citySlug().equals(citySlug)) {
                return i + 1;
            }
        }
        return null;
    }
}
