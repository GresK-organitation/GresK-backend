package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.account.domain.model.AccountId;
import com.gresk.modules.tastemaker.application.command.CreateRecommendationCommand;
import com.gresk.modules.tastemaker.application.port.in.CreateRecommendationPort;
import com.gresk.modules.tastemaker.domain.exception.TastemakerForbiddenException;
import com.gresk.modules.tastemaker.domain.exception.TastemakerNotFoundException;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationTargetType;
import com.gresk.modules.tastemaker.domain.model.SponsorshipInfo;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateRecommendationUseCase implements CreateRecommendationPort {

    private final TastemakerRepository tastemakerRepository;
    private final RecommendationRepository recommendationRepository;

    @Override
    @Transactional
    public Recommendation execute(CreateRecommendationCommand command) {
        AccountId accountId = AccountId.of(UUID.fromString(command.requesterAccountId()));
        TastemakerProfile tastemaker = tastemakerRepository.findByAccountId(accountId)
                .orElseThrow(() -> new TastemakerNotFoundException("No hay perfil de tastemaker para esta cuenta"));
        if (!tastemaker.isActive()) {
            throw new TastemakerForbiddenException("Este tastemaker ya no está activo");
        }

        RecommendationTargetType targetType = RecommendationTargetType.valueOf(command.targetType());
        UUID targetId = UUID.fromString(command.targetId());
        SponsorshipInfo sponsorship = command.sponsored()
                ? new SponsorshipInfo(true, command.sponsorName())
                : SponsorshipInfo.ORGANIC;

        Recommendation recommendation = Recommendation.draft(
                tastemaker.getId(), targetType, targetId, command.note(), sponsorship);
        return recommendationRepository.save(recommendation);
    }
}
