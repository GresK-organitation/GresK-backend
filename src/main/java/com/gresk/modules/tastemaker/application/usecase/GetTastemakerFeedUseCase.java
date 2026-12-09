package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerFollowerRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Feed cronológico (sin ranking ML, per alcance de MVP) de las
 * recomendaciones publicadas por los tastemakers que sigue el usuario.
 */
@Service
@RequiredArgsConstructor
public class GetTastemakerFeedUseCase {

    private static final int MAX_FOLLOWED_TASTEMAKERS = 500;

    private final TastemakerFollowerRepository followerRepository;
    private final RecommendationRepository recommendationRepository;

    @Transactional(readOnly = true)
    public List<Recommendation> execute(String userId, int page, int size) {
        List<TastemakerId> followed = followerRepository.findFollowedTastemakerIds(
                UserId.from(userId), PageRequest.of(0, MAX_FOLLOWED_TASTEMAKERS));
        if (followed.isEmpty()) {
            return List.of();
        }
        return recommendationRepository.findPublishedByTastemakerIds(followed, PageRequest.of(page, size));
    }
}
