package com.gresk.modules.review.application.dto;

import com.gresk.modules.review.domain.model.Review;

/**
 * Una reseña con sus «me gusta».
 *
 * @param likedByViewer si le gusta a quien pregunta
 * @param authorName    {@code null} si la pide su propio autor o si su cuenta ya no existe
 */
public record ReviewDetails(Review review, int likeCount, boolean likedByViewer, String authorName) {}
