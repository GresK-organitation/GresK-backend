package com.gresk.modules.promoter.application.usecase;

import com.gresk.modules.promoter.application.dto.RecentArtistDTO;
import com.gresk.modules.promoter.application.port.in.GetRecentArtistsPort;
import com.gresk.modules.promoter.infrastructure.persitence.PromoterRecentArtistsQueryRepository;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetRecentArtistsUseCase implements GetRecentArtistsPort {

    private static final int LIMIT = 10;

    private final PromoterRecentArtistsQueryRepository recentArtistsQueryRepository;
    private final ImageUrlResolverPort imageUrlResolver;

    @Override
    public List<RecentArtistDTO> execute(UUID accountId) {
        return recentArtistsQueryRepository.findRecentArtists(accountId, LIMIT).stream()
                .map(row -> {
                    String assetId = row.getImageAssetId();
                    AssetId imageAssetId = (assetId != null && !assetId.isBlank()) ? AssetId.of(assetId) : null;
                    return new RecentArtistDTO(
                            row.getArtistId().toString(),
                            row.getName(),
                            imageUrlResolver.resolveOrDefault(imageAssetId)
                    );
                })
                .toList();
    }
}
