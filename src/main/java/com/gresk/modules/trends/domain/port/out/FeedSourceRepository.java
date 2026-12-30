package com.gresk.modules.trends.domain.port.out;

import com.gresk.modules.trends.domain.model.FeedSource;
import com.gresk.modules.trends.domain.model.FeedSourceId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.List;
import java.util.Optional;

/** El catálogo de medios. */
public interface FeedSourceRepository {

    void save(FeedSource feedSource);

    Optional<FeedSource> findById(FeedSourceId id);

    boolean existsByFeedUrl(String feedUrl);

    /** En cualquier estado, el último registrado primero. */
    PageResult<FeedSource> findPage(PageQuery page);

    /** Los que se leen. Son unas decenas: los registra a mano un admin. */
    List<FeedSource> findApproved();
}
