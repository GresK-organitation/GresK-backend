package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.application.command.RegisterFeedSourceCommand;
import com.gresk.modules.trends.application.port.in.RegisterFeedSourceUseCase;
import com.gresk.modules.trends.domain.exception.DuplicateFeedSourceException;
import com.gresk.modules.trends.domain.model.FeedSource;
import com.gresk.modules.trends.domain.port.out.FeedSourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional
public class RegisterFeedSourceService implements RegisterFeedSourceUseCase {

    private final FeedSourceRepository feedSources;

    @Override
    public FeedSource execute(RegisterFeedSourceCommand command) {
        if (feedSources.existsByFeedUrl(command.feedUrl())) throw new DuplicateFeedSourceException(command.feedUrl());
        FeedSource feedSource = FeedSource.register(command.name(), command.feedUrl(), command.sourceUrl(), Instant.now());
        feedSources.save(feedSource);
        return feedSource;
    }
}
