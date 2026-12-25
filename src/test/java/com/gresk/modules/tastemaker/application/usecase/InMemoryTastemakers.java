package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.domain.model.Recommendation;
import com.gresk.modules.tastemaker.domain.model.RecommendationAttribution;
import com.gresk.modules.tastemaker.domain.model.RecommendationId;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationAttributionRepository;
import com.gresk.modules.tastemaker.domain.port.out.RecommendationRepository;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerFollowerRepository;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.id.UserId;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

/** Los creadores, sus seguidores, sus recomendaciones y las compras que traen, en memoria. */
class InMemoryTastemakers implements TastemakerRepository, RecommendationRepository, RecommendationAttributionRepository,
        TastemakerFollowerRepository {

    private record Follow(TastemakerId tastemaker, UserId user) {}

    private final Map<TastemakerId, TastemakerProfile> tastemakers = new LinkedHashMap<>();
    private final Map<RecommendationId, Recommendation> recommendations = new LinkedHashMap<>();
    private final Map<UUID, RecommendationAttribution> attributions = new HashMap<>();
    private final Set<Follow> follows = new LinkedHashSet<>();

    @Override
    public TastemakerProfile save(TastemakerProfile tastemaker) {
        tastemakers.put(tastemaker.getId(), tastemaker);
        return tastemaker;
    }

    @Override
    public Optional<TastemakerProfile> findById(TastemakerId id) {
        return Optional.ofNullable(tastemakers.get(id));
    }

    @Override
    public Optional<TastemakerProfile> findByAccount(AccountId accountId) {
        return tastemakers.values().stream().filter(tastemaker -> tastemaker.belongsTo(accountId)).findFirst();
    }

    @Override
    public PageResult<TastemakerProfile> findByStatus(TastemakerStatus status, PageQuery page) {
        return page(tastemakers.values().stream().filter(tastemaker -> tastemaker.getStatus() == status), page);
    }

    @Override
    public Recommendation save(Recommendation recommendation) {
        recommendations.put(recommendation.getId(), recommendation);
        return recommendation;
    }

    @Override
    public Optional<Recommendation> findById(RecommendationId id) {
        return Optional.ofNullable(recommendations.get(id));
    }

    @Override
    public PageResult<Recommendation> findByTastemaker(TastemakerId tastemakerId, PageQuery page) {
        return page(recommendations.values().stream().filter(item -> item.getTastemakerId().equals(tastemakerId)), page);
    }

    @Override
    public PageResult<Recommendation> findPublishedBy(Collection<TastemakerId> tastemakerIds, PageQuery page) {
        return page(recommendations.values().stream().filter(item -> item.isPublished() && tastemakerIds.contains(item.getTastemakerId())
                && tastemakers.get(item.getTastemakerId()).isActive()), page);
    }

    @Override
    public void saveIfAbsent(RecommendationAttribution attribution) {
        attributions.putIfAbsent(attribution.ticketId(), attribution);
    }

    Collection<RecommendationAttribution> attributions() {
        return attributions.values();
    }

    @Override
    public void follow(TastemakerId tastemakerId, UserId userId) {
        follows.add(new Follow(tastemakerId, userId));
    }

    @Override
    public void unfollow(TastemakerId tastemakerId, UserId userId) {
        follows.remove(new Follow(tastemakerId, userId));
    }

    @Override
    public PageResult<UserId> findFollowers(TastemakerId tastemakerId, PageQuery page) {
        return page(follows.stream().filter(follow -> follow.tastemaker().equals(tastemakerId)).map(Follow::user), page);
    }

    @Override
    public PageResult<TastemakerId> findFollowed(UserId userId, PageQuery page) {
        return page(follows.stream().filter(follow -> follow.user().equals(userId)).map(Follow::tastemaker), page);
    }

    private static <T> PageResult<T> page(Stream<T> found, PageQuery page) {
        List<T> all = found.toList();
        return new PageResult<>(all.stream().skip(page.offset()).limit(page.size()).toList(), page, all.size());
    }
}
