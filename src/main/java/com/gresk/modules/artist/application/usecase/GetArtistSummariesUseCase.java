package com.gresk.modules.artist.application.usecase;

import com.gresk.modules.artist.application.port.in.GetArtistSummariesPort;
import com.gresk.modules.artist.domain.model.ArtistSummary;
import com.gresk.modules.artist.domain.port.out.ArtistSummaryQueryPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistSummariesUseCase implements GetArtistSummariesPort {

    private final ArtistSummaryQueryPort summaryQuery;

    @Override
    public Map<String, ArtistSummary> execute(String promoterId) {
        return summaryQuery.findByPromoterId(PromoterId.of(promoterId), Instant.now());
    }
}
