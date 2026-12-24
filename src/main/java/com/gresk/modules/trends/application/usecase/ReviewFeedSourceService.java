package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.application.port.in.ReviewFeedSourceUseCase;
import com.gresk.modules.trends.domain.exception.FeedSourceNotFoundException;
import com.gresk.modules.trends.domain.model.FeedSource;
import com.gresk.modules.trends.domain.model.FeedSourceId;
import com.gresk.modules.trends.domain.port.out.FeedSourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewFeedSourceService implements ReviewFeedSourceUseCase {

    private final FeedSourceRepository feedSources;

    @Override
    public FeedSource approve(FeedSourceId id, UUID adminId) {
        return change(id, source -> source.approve(adminId, Instant.now()));
    }

    @Override
    public FeedSource reject(FeedSourceId id, UUID adminId) {
        return change(id, source -> source.reject(adminId, Instant.now()));
    }

    private FeedSource change(FeedSourceId id, Consumer<FeedSource> decision) {
        FeedSource source = feedSources.findById(id).orElseThrow(() -> new FeedSourceNotFoundException(id));
        decision.accept(source);
        feedSources.save(source);
        return source;
    }
}
