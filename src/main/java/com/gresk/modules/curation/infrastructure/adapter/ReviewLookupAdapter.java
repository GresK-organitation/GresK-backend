package com.gresk.modules.curation.infrastructure.adapter;

import com.gresk.modules.curation.domain.port.out.ReviewLookupPort;
import com.gresk.modules.review.api.ReviewApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ReviewLookupAdapter implements ReviewLookupPort {

    private final ReviewApi reviews;

    @Override
    public boolean existsById(UUID reviewId) {
        return reviews.exists(reviewId);
    }
}
