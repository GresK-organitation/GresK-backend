package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.application.dto.profile.ArtistWithSummary;
import com.gresk.modules.artist.application.port.in.profile.ListMyArtistsUseCase;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistSummary;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.modules.artist.domain.port.out.profile.ArtistSummaryRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListMyArtistsService implements ListMyArtistsUseCase {

    private final ArtistRepository artists;
    private final ArtistSummaryRepository summaries;

    @Override
    public PageResult<ArtistWithSummary> execute(UUID promoterId, PageQuery page) {
        PageResult<Artist> found = artists.findByPromoterId(PromoterId.of(promoterId), page);
        Map<ArtistId, ArtistSummary> activity = summaries.findByArtistIds(found.content().stream().map(Artist::getId).toList(),
                Instant.now());
        return found.map(artist -> new ArtistWithSummary(artist, activity.get(artist.getId())));
    }
}
