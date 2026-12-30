package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.application.command.CreateRecommendationCommand;
import com.gresk.modules.tastemaker.application.port.in.CreateRecommendationUseCase;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.SponsorshipInfo;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateRecommendationService implements CreateRecommendationUseCase {

    private final RecommendationRepository recommendations;
    private final TastemakerAccess access;

    @Override
    public Recommendation execute(CreateRecommendationCommand command) {
        TastemakerProfile tastemaker = access.ofAccount(command.accountId());
        TastemakerAccess.requireActive(tastemaker);
        return recommendations.save(Recommendation.draft(tastemaker.getId(), command.targetType(), command.targetId(), command.note(),
                new SponsorshipInfo(command.sponsored(), command.sponsored() ? command.sponsorName() : null)));
    }
}
