package com.gresk.modules.trends.application.usecase;

import com.gresk.modules.trends.domain.model.Chronicle;
import com.gresk.modules.trends.domain.model.ChronicleId;
import com.gresk.modules.trends.domain.model.ChronicleStatus;
import com.gresk.modules.trends.domain.model.FeedSource;
import com.gresk.modules.trends.domain.model.FeedSourceId;
import com.gresk.modules.trends.domain.port.out.ChronicleRepository;
import com.gresk.modules.trends.domain.port.out.FeedSourceRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Medios y crónicas en memoria. */
final class InMemoryTrends {

    final Sources sources = new Sources();
    final Chronicles chronicles = new Chronicles();

    static final class Sources implements FeedSourceRepository {

        private final Map<FeedSourceId, FeedSource> byId = new LinkedHashMap<>();

        @Override
        public void save(FeedSource feedSource) {
            byId.put(feedSource.getId(), feedSource);
        }

        @Override
        public Optional<FeedSource> findById(FeedSourceId id) {
            return Optional.ofNullable(byId.get(id));
        }

        @Override
        public boolean existsByFeedUrl(String feedUrl) {
            return byId.values().stream().anyMatch(source -> source.getFeedUrl().equals(feedUrl));
        }

        @Override
        public PageResult<FeedSource> findPage(PageQuery page) {
            return new PageResult<>(List.copyOf(byId.values()), page, byId.size());
        }

        @Override
        public List<FeedSource> findApproved() {
            return byId.values().stream().filter(FeedSource::isApproved).toList();
        }
    }

    static final class Chronicles implements ChronicleRepository {

        final Map<ChronicleId, Chronicle> byId = new LinkedHashMap<>();

        @Override
        public void saveAll(List<Chronicle> chronicles) {
            chronicles.forEach(this::save);
        }

        @Override
        public void save(Chronicle chronicle) {
            byId.put(chronicle.getId(), chronicle);
        }

        @Override
        public Optional<Chronicle> findById(ChronicleId id) {
            return Optional.ofNullable(byId.get(id));
        }

        @Override
        public PageResult<Chronicle> findPublished(PageQuery page) {
            List<Chronicle> published = byId.values().stream().filter(c -> c.getStatus() == ChronicleStatus.PUBLISHED).toList();
            return new PageResult<>(published, page, published.size());
        }

        @Override
        public Set<String> findKnownGuids(FeedSourceId feedSourceId, Collection<String> guids) {
            return byId.values().stream().filter(c -> c.getFeedSourceId().equals(feedSourceId)).map(Chronicle::getGuid)
                    .filter(guids::contains).collect(Collectors.toUnmodifiableSet());
        }

        @Override
        public Set<String> findKnownLinks(Collection<String> links) {
            return byId.values().stream().map(Chronicle::getLink).filter(links::contains).collect(Collectors.toUnmodifiableSet());
        }
    }
}
