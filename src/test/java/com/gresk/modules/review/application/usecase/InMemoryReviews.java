package com.gresk.modules.review.application.usecase;

import com.gresk.modules.review.domain.model.Review;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.ReviewId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

class InMemoryReviews implements ReviewRepository {

    private final Map<ReviewId, Review> reviews = new LinkedHashMap<>();
    private final Map<ReviewId, Set<UserId>> likes = new HashMap<>();

    @Override
    public Review save(Review review) {
        reviews.put(review.getId(), review);
        return review;
    }

    @Override
    public Optional<Review> findById(ReviewId id) {
        return Optional.ofNullable(reviews.get(id));
    }

    @Override
    public boolean existsById(ReviewId id) {
        return reviews.containsKey(id);
    }

    @Override
    public boolean existsByTicketId(TicketId ticketId) {
        return !findByTicketIds(List.of(ticketId)).isEmpty();
    }

    @Override
    public List<Review> findByTicketIds(Collection<TicketId> ticketIds) {
        return where(review -> ticketIds.contains(review.getTicketId()));
    }

    @Override
    public PageResult<Review> findByUser(UserId userId, PageQuery page) {
        return page(where(review -> review.getUserId().equals(userId)), page);
    }

    @Override
    public PageResult<Review> findPublishedByEvent(EventId eventId, PageQuery page) {
        return page(where(review -> review.isPublished() && review.getEventId().equals(eventId)), page);
    }

    @Override
    public PageResult<Review> findPublishedByAuthors(Collection<UserId> authorIds, PageQuery page) {
        return page(where(review -> review.isPublished() && authorIds.contains(review.getUserId())), page);
    }

    @Override
    public boolean addLike(ReviewId id, UserId userId) {
        return likes.computeIfAbsent(id, key -> new HashSet<>()).add(userId);
    }

    @Override
    public void removeLike(ReviewId id, UserId userId) {
        likes.getOrDefault(id, new HashSet<>()).remove(userId);
    }

    @Override
    public Map<ReviewId, Integer> countLikes(Collection<ReviewId> ids) {
        return ids.stream().filter(likes::containsKey).collect(Collectors.toMap(Function.identity(), id -> likes.get(id).size()));
    }

    @Override
    public Set<ReviewId> findLikedBy(UserId userId, Collection<ReviewId> ids) {
        return ids.stream().filter(id -> likes.getOrDefault(id, Set.of()).contains(userId)).collect(Collectors.toSet());
    }

    private List<Review> where(Predicate<Review> condition) {
        return reviews.values().stream().filter(condition).toList();
    }

    private static PageResult<Review> page(List<Review> found, PageQuery page) {
        return new PageResult<>(found.stream().skip(page.offset()).limit(page.size()).toList(), page, found.size());
    }
}
