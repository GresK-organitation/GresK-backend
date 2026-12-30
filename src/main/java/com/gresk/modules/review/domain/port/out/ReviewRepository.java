package com.gresk.modules.review.domain.port.out;

import com.gresk.modules.review.domain.model.Review;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.ReviewId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Reseñas y sus «me gusta». Las listas van de la más reciente a la más antigua. */
public interface ReviewRepository {

    /** @throws com.gresk.modules.review.domain.exception.ReviewAlreadyExistsException si esa entrada ya tiene reseña */
    Review save(Review review);

    Optional<Review> findById(ReviewId id);

    boolean existsById(ReviewId id);

    boolean existsByTicketId(TicketId ticketId);

    /** Las que existan para esas entradas, sin un orden concreto. */
    List<Review> findByTicketIds(Collection<TicketId> ticketIds);

    /** Las de una persona, también las ocultas. */
    PageResult<Review> findByUser(UserId userId, PageQuery page);

    PageResult<Review> findPublishedByEvent(EventId eventId, PageQuery page);

    PageResult<Review> findPublishedByAuthors(Collection<UserId> authorIds, PageQuery page);

    /** @return {@code false} si a esa persona ya le gustaba */
    boolean addLike(ReviewId id, UserId userId);

    /** No hace nada si no le gustaba. */
    void removeLike(ReviewId id, UserId userId);

    /** Cuántos «me gusta» tiene cada una. Las que no tienen ninguno no aparecen. */
    Map<ReviewId, Integer> countLikes(Collection<ReviewId> ids);

    /** Cuáles de esas le gustan a esa persona. */
    Set<ReviewId> findLikedBy(UserId userId, Collection<ReviewId> ids);
}
