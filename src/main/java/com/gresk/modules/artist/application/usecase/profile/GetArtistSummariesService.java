package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.application.port.in.profile.GetArtistSummariesUseCase;
import com.gresk.modules.artist.domain.model.profile.ArtistSummary;
import com.gresk.modules.artist.domain.port.out.profile.ArtistSummaryRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistSummariesService implements GetArtistSummariesUseCase {

    private final ArtistSummaryRepository summaryQuery;

    @Override
    public Map<String, ArtistSummary> execute(String promoterId) {
        return summaryQuery.findByPromoterId(PromoterId.of(promoterId), Instant.now());
    }
}
