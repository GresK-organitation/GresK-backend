package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.application.port.in.ListFeedSourcesUseCase;
import com.gresk.modules.trends.domain.model.FeedSource;
import com.gresk.modules.trends.domain.port.out.FeedSourceRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListFeedSourcesService implements ListFeedSourcesUseCase {

    private final FeedSourceRepository feedSources;

    @Override
    public PageResult<FeedSource> execute(PageQuery page) {
        return feedSources.findPage(page);
    }
}
