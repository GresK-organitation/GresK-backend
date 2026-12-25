package com.gresk.modules.review.application.usecase;

import com.gresk.modules.review.application.dto.ReviewDetails;
import com.gresk.modules.review.application.port.in.GetUserReviewsUseCase;
import com.gresk.modules.review.domain.port.out.ReviewRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetUserReviewsService implements GetUserReviewsUseCase {

    private final ReviewRepository reviews;
    private final ReviewDetailsAssembler details;

    @Override
    public PageResult<ReviewDetails> execute(UUID userId, PageQuery page) {
        return details.of(reviews.findByUser(UserId.of(userId), page), userId);
    }
}
