package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.account.domain.model.AccountId;
import com.gresk.modules.tastemaker.application.command.RetractRecommendationCommand;
import com.gresk.modules.tastemaker.application.port.in.RetractRecommendationPort;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RetractRecommendationUseCase implements RetractRecommendationPort {

    private final RecommendationRepository recommendationRepository;
    private final RecommendationOwnershipGuard ownershipGuard;

    @Override
    @Transactional
    public Recommendation execute(RetractRecommendationCommand command) {
        RecommendationId id = RecommendationId.of(command.recommendationId());
        AccountId requesterAccountId = AccountId.of(UUID.fromString(command.requesterAccountId()));
        RecommendationOwnershipGuard.Owned owned = ownershipGuard.requireOwned(id, requesterAccountId);

        owned.recommendation().retract();
        return recommendationRepository.save(owned.recommendation());
    }
}
