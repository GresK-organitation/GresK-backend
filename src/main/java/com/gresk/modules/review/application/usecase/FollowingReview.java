package com.gresk.modules.review.application.usecase;

/**
 * Reseña de alguien a quien sigue el usuario, con el contexto mínimo para pintarla sin más
 * llamadas: autor (id y nombre) y evento (título y portada).
 */
public record FollowingReview(
        ReviewWithLikeContext context,
        String authorId,
        String authorName,
        String eventTitle,
        String eventCoverImage
) {}
