package com.gresk.modules.review.infrastructure.persistence.adapter;

import com.gresk.modules.review.domain.exception.ReviewAlreadyExistsException;
import com.gresk.modules.review.domain.model.Review;
import com.gresk.modules.review.domain.model.ReviewStatus;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.modules.review.infrastructure.persistence.entity.ReviewEntity;
import com.gresk.modules.review.infrastructure.persistence.mapper.ReviewEntityMapper;
import com.gresk.modules.review.infrastructure.persistence.repository.ReviewJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.ReviewId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewPersistenceAdapter implements ReviewRepository {

    private static final String ONE_REVIEW_PER_TICKET = "uq_reviews_ticket";
    private static final Sort LATEST_FIRST = Sort.by("createdAt", "id").descending();

    private final ReviewJpaRepository jpa;
    private final ReviewEntityMapper mapper;
    private final JdbcClient jdbc;

    @Override
    @Transactional
    public Review save(Review review) {
        ReviewEntity changed = mapper.toEntity(review);
        ReviewEntity saved = jpa.findById(changed.getId()).orElse(changed);
        if (saved != changed) saved.update(changed);
        try {
            // Con flush, las medias que se calculan después con SQL ya la ven, y un duplicado salta aquí.
            return mapper.toDomain(jpa.saveAndFlush(saved));
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof ConstraintViolationException violation
                    && ONE_REVIEW_PER_TICKET.equals(violation.getConstraintName())) {
                throw new ReviewAlreadyExistsException();
            }
            throw e;
        }
    }

    @Override
    public Optional<Review> findById(ReviewId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public boolean existsById(ReviewId id) {
        return jpa.existsById(id.value());
    }

    @Override
    public boolean existsByTicketId(TicketId ticketId) {
        return jpa.existsByTicketId(ticketId.value());
    }

    @Override
    public List<Review> findByTicketIds(Collection<TicketId> ticketIds) {
        return jpa.findByTicketIdIn(ticketIds.stream().map(TicketId::value).toList()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public PageResult<Review> findByUser(UserId userId, PageQuery page) {
        return toResult(jpa.findByUserId(userId.value(), latestFirst(page)), page);
    }

    @Override
    public PageResult<Review> findPublishedByEvent(EventId eventId, PageQuery page) {
        return toResult(jpa.findByEventIdAndStatus(eventId.value(), ReviewStatus.PUBLISHED, latestFirst(page)), page);
    }

    @Override
    public PageResult<Review> findPublishedByAuthors(Collection<UserId> authorIds, PageQuery page) {
        return toResult(jpa.findByUserIdInAndStatus(authorIds.stream().map(UserId::value).toList(), ReviewStatus.PUBLISHED,
                latestFirst(page)), page);
    }

    @Override
    @Transactional
    public boolean addLike(ReviewId id, UserId userId) {
        return jdbc.sql("INSERT INTO review_likes (review_id, user_id) VALUES (:id, :userId) ON CONFLICT DO NOTHING")
                .param("id", id.value()).param("userId", userId.value()).update() == 1;
    }

    @Override
    @Transactional
    public void removeLike(ReviewId id, UserId userId) {
        jdbc.sql("DELETE FROM review_likes WHERE review_id = :id AND user_id = :userId")
                .param("id", id.value()).param("userId", userId.value()).update();
    }

    @Override
    public Map<ReviewId, Integer> countLikes(Collection<ReviewId> ids) {
        Map<ReviewId, Integer> likes = new HashMap<>();
        jdbc.sql("SELECT review_id, COUNT(*) AS likes FROM review_likes WHERE review_id IN (:ids) GROUP BY review_id")
                .param("ids", ids.stream().map(ReviewId::value).toList())
                .query(row -> {
                    likes.put(new ReviewId(row.getObject("review_id", UUID.class)), row.getInt("likes"));
                });
        return likes;
    }

    @Override
    public Set<ReviewId> findLikedBy(UserId userId, Collection<ReviewId> ids) {
        return jdbc.sql("SELECT review_id FROM review_likes WHERE user_id = :userId AND review_id IN (:ids)")
                .param("userId", userId.value()).param("ids", ids.stream().map(ReviewId::value).toList())
                .query(UUID.class).stream().map(ReviewId::new).collect(Collectors.toSet());
    }

    private static Pageable latestFirst(PageQuery page) {
        return Pages.toPageable(page, LATEST_FIRST);
    }

    private PageResult<Review> toResult(Page<ReviewEntity> found, PageQuery page) {
        return Pages.toResult(found, page, mapper::toDomain);
    }
}
