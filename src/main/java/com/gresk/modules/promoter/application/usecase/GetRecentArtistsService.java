package com.gresk.modules.promoter.application.usecase;

import com.gresk.modules.promoter.application.port.in.GetRecentArtistsUseCase;
import com.gresk.modules.promoter.domain.model.RecentArtist;
import com.gresk.modules.promoter.domain.port.out.RecentArtistsPort;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetRecentArtistsService implements GetRecentArtistsUseCase {

    private static final int LIMIT = 10;

    private final RecentArtistsPort artists;

    @Override
    public List<RecentArtist> execute(UUID promoterId) {
        return artists.findRecent(PromoterId.of(promoterId), LIMIT);
    }
}
