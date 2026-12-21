package com.gresk.modules.promoter.application.usecase;

import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.discovery.domain.model.valueobject.CitySlug;
import com.gresk.modules.promoter.application.dto.CityDemandLeadDTO;
import com.gresk.modules.promoter.application.port.in.GetBringThemBoardPort;
import com.gresk.modules.promoter.application.query.BringThemBoardQuery;
import com.gresk.modules.promoter.domain.exception.PromoterNotFoundException;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.modules.promoter.domain.port.out.PromoterRepositoryPort;
import com.gresk.modules.promoter.infrastructure.persitence.CityDemandLeadRow;
import com.gresk.modules.promoter.infrastructure.persitence.PromoterCityDemandQueryRepository;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Board de demanda "Bring Them" por ciudad, para cualquier promotor con base
 * en esa ciudad — no está ligado a quién generó el lead, es dato de mercado.
 */
@Service
@RequiredArgsConstructor
public class GetBringThemBoardUseCase implements GetBringThemBoardPort {

    private static final int DEFAULT_MIN_VOTES = 1;
    private static final int DEFAULT_LIMIT = 20;

    private final PromoterCityDemandQueryRepository queryRepository;
    private final PromoterRepositoryPort promoterRepository;
    private final ImageUrlResolverPort imageUrlResolver;

    @Override
    public List<CityDemandLeadDTO> execute(BringThemBoardQuery query) {
        String citySlug = resolveCitySlug(query);
        int minVotes = query.minVotes() > 0 ? query.minVotes() : DEFAULT_MIN_VOTES;
        int limit = query.limit() > 0 ? PageQuery.limit(query.limit()) : DEFAULT_LIMIT;

        return queryRepository.findLeadsByCity(citySlug, minVotes, limit).stream()
                .map(this::toDto)
                .toList();
    }

    private String resolveCitySlug(BringThemBoardQuery query) {
        if (query.citySlug() != null && !query.citySlug().isBlank()) {
            return CitySlug.fromRaw(query.citySlug()).value();
        }
        PromoterId promoterId = PromoterId.of(query.accountId().toString());
        var promoter = promoterRepository.findById(promoterId)
                .orElseThrow(() -> new PromoterNotFoundException(promoterId.value().toString()));
        return CitySlug.fromRaw(promoter.getAddress().city().value()).value();
    }

    private CityDemandLeadDTO toDto(CityDemandLeadRow row) {
        long active = row.getActiveCount();
        long verified = row.getVerifiedAttendeeCount();
        double share = active == 0 ? 0.0 : (double) verified / active;

        String assetId = row.getImageAssetId();
        AssetId imageAssetId = (assetId != null && !assetId.isBlank()) ? AssetId.of(assetId) : null;

        return new CityDemandLeadDTO(
                row.getArtistId().toString(),
                row.getArtistName(),
                imageUrlResolver.resolveOrDefault(imageAssetId),
                row.getCitySlug(),
                row.getCityDisplayName(),
                active,
                verified,
                share
        );
    }
}
