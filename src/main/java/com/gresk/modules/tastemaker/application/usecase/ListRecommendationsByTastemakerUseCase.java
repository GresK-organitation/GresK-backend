package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.account.domain.model.AccountId;
import com.gresk.modules.tastemaker.domain.exception.TastemakerForbiddenException;
import com.gresk.modules.tastemaker.domain.exception.TastemakerNotFoundException;
import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListRecommendationsByTastemakerUseCase {

    private final RecommendationRepository recommendationRepository;
    private final TastemakerRepository tastemakerRepository;

    /** Vista pública del perfil: solo recomendaciones publicadas. */
    @Transactional(readOnly = true)
    public List<Recommendation> executePublished(String tastemakerId, int page, int size) {
        return recommendationRepository.findPublishedByTastemakerIds(
                List.of(TastemakerId.of(tastemakerId)), PageRequest.of(page, size));
    }

    /** Vista de gestión del propio tastemaker — incluye DRAFT/RETRACTED, requiere ser el dueño. */
    @Transactional(readOnly = true)
    public List<Recommendation> executeOwn(String tastemakerId, String requesterAccountId, int page, int size) {
        TastemakerId id = TastemakerId.of(tastemakerId);
        TastemakerProfile tastemaker = tastemakerRepository.findById(id)
                .orElseThrow(() -> new TastemakerNotFoundException("Tastemaker not found: " + tastemakerId));

        AccountId requester = AccountId.of(UUID.fromString(requesterAccountId));
        if (!tastemaker.getAccountId().equals(requester)) {
            throw new TastemakerForbiddenException("Este perfil no pertenece a esta cuenta");
        }
        return recommendationRepository.findByTastemakerId(id, PageRequest.of(page, size));
    }
}
