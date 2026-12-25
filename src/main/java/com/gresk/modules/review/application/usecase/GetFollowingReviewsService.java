package com.gresk.modules.review.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.review.application.dto.FollowingReview;
import com.gresk.modules.review.application.dto.ReviewDetails;
import com.gresk.modules.review.application.port.in.GetFollowingReviewsUseCase;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.modules.social.api.SocialApi;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetFollowingReviewsService implements GetFollowingReviewsUseCase {

    /** Tope de personas seguidas que se miran, para que la consulta no crezca sin límite. */
    private static final int MAX_FOLLOWING = 500;

    private final SocialApi social;
    private final EventApi events;
    private final ReviewRepository reviews;
    private final ReviewDetailsAssembler details;

    @Override
    public PageResult<FollowingReview> execute(UUID userId, PageQuery page) {
        List<UserId> following = social.findFollowing(userId, MAX_FOLLOWING).stream().map(UserId::of).toList();
        if (following.isEmpty()) return new PageResult<>(List.of(), page, 0);
        PageResult<ReviewDetails> found = details.withAuthors(reviews.findPublishedByAuthors(following, page), userId);
        Map<UUID, EventView> byId = events.findAll(found.content().stream().map(GetFollowingReviewsService::eventIdOf).toList());
        return found.map(review -> new FollowingReview(review, byId.get(eventIdOf(review))));
    }

    private static UUID eventIdOf(ReviewDetails details) {
        return details.review().getEventId().value();
    }
}
