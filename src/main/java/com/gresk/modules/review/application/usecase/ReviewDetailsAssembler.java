package com.gresk.modules.review.application.usecase;

import com.gresk.modules.review.application.dto.ReviewDetails;
import com.gresk.modules.review.domain.model.Review;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.modules.user.api.UserApi;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ReviewId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Completa las reseñas con sus «me gusta» y su autor, con una consulta por dato para toda la página. */
@Component
@RequiredArgsConstructor
class ReviewDetailsAssembler {

    private final ReviewRepository reviews;
    private final UserApi users;

    /** Sin nombre de autor: quien pregunta es su autor o ya la tiene en pantalla. */
    ReviewDetails of(Review review, UUID viewerId) {
        return withLikes(List.of(review), viewerId, Map.of()).getFirst();
    }

    PageResult<ReviewDetails> of(PageResult<Review> page, UUID viewerId) {
        return new PageResult<>(withLikes(page.content(), viewerId, Map.of()), page.query(), page.total());
    }

    PageResult<ReviewDetails> withAuthors(PageResult<Review> page, UUID viewerId) {
        Set<UUID> authorIds = page.content().stream().map(review -> review.getUserId().value()).collect(Collectors.toSet());
        Map<UUID, String> names = new HashMap<>();
        users.findAll(authorIds).forEach(author -> names.put(author.id(), author.name()));
        return new PageResult<>(withLikes(page.content(), viewerId, names), page.query(), page.total());
    }

    private List<ReviewDetails> withLikes(List<Review> page, UUID viewerId, Map<UUID, String> names) {
        if (page.isEmpty()) return List.of();
        List<ReviewId> ids = page.stream().map(Review::getId).toList();
        Map<ReviewId, Integer> likes = reviews.countLikes(ids);
        Set<ReviewId> liked = reviews.findLikedBy(UserId.of(viewerId), ids);
        return page.stream().map(review -> new ReviewDetails(review, likes.getOrDefault(review.getId(), 0),
                liked.contains(review.getId()), names.get(review.getUserId().value()))).toList();
    }
}
