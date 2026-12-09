package com.gresk.modules.review.application.usecase;

import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.modules.review.domain.model.Review;
import com.gresk.modules.review.domain.model.ReviewId;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.modules.social.domain.model.UserSummary;
import com.gresk.modules.social.domain.port.out.UserDirectoryPort;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Reseñas publicadas por las personas a las que sigue el usuario (follows aceptados),
 * de más reciente a más antigua. No exige haber ido al mismo evento.
 */
@Service
@RequiredArgsConstructor
public class GetFollowingReviewsUseCase {

    /** Tope de seguidos considerados; evita IN gigantes si alguien sigue a miles de personas. */
    private static final int MAX_FOLLOWING = 500;

    private final UserFollowRepository userFollowRepository;
    private final UserDirectoryPort    userDirectoryPort;
    private final ReviewRepository     reviewRepository;
    private final EventRepository      eventRepository;

    @Transactional(readOnly = true)
    public List<FollowingReview> execute(String currentUserId, int page, int size) {
        UserId me = UserId.from(currentUserId);

        List<UserId> followingIds = userFollowRepository.findFollowingIds(me, PageRequest.of(0, MAX_FOLLOWING));
        if (followingIds.isEmpty()) return List.of();

        List<Review> reviews = reviewRepository.findPublishedByUserIds(followingIds, page, size);
        if (reviews.isEmpty()) return List.of();

        List<ReviewId> reviewIds = reviews.stream().map(Review::getId).toList();
        Map<ReviewId, Integer> likeCounts = reviewRepository.countLikesByReviewIds(reviewIds);
        Set<ReviewId> likedByMe = reviewRepository.findLikedReviewIdsByUser(reviewIds, me);

        List<UserId> authorIds = reviews.stream().map(Review::getUserId).distinct().toList();
        Map<UserId, UserSummary> authors = userDirectoryPort.findSummaries(authorIds).stream()
                .collect(Collectors.toMap(UserSummary::id, u -> u, (a, b) -> a));

        Map<EventId, Event> events = new HashMap<>();
        for (Review r : reviews) {
            events.computeIfAbsent(r.getEventId(), id -> eventRepository.findById(id).orElse(null));
        }

        return reviews.stream()
                .map(r -> {
                    UserSummary author = authors.get(r.getUserId());
                    Event event = events.get(r.getEventId());
                    String cover = event != null && event.getCoverImage() != null && !event.getCoverImage().isEmpty()
                            ? event.getCoverImage().value() : null;
                    return new FollowingReview(
                            new ReviewWithLikeContext(
                                    r,
                                    likeCounts.getOrDefault(r.getId(), 0),
                                    likedByMe.contains(r.getId())),
                            r.getUserId().value().toString(),
                            author != null ? author.name() : null,
                            event != null ? event.getTitle() : null,
                            cover);
                })
                .toList();
    }
}
