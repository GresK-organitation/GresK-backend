package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.model.RiderStatus;
import com.gresk.modules.rider.domain.port.out.RiderRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.RiderId;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class InMemoryRiders implements RiderRepository {

    private final Map<RiderId, Rider> saved = new LinkedHashMap<>();

    @Override
    public Rider save(Rider rider) {
        saved.put(rider.getId(), rider);
        return rider;
    }

    @Override
    public Optional<Rider> findById(RiderId id) {
        return Optional.ofNullable(saved.get(id));
    }

    @Override
    public Optional<Rider> findByIdAndPromoter(RiderId id, PromoterId promoterId) {
        return findById(id).filter(rider -> rider.getPromoterId().equals(promoterId));
    }

    @Override
    public List<Rider> findAllByPromoter(Collection<RiderId> ids, PromoterId promoterId) {
        return ids.stream().map(id -> findByIdAndPromoter(id, promoterId)).flatMap(Optional::stream).toList();
    }

    @Override
    public PageResult<Rider> findPage(PromoterId promoterId, ArtistId artistId, PageQuery page) {
        List<Rider> found = saved.values().stream().filter(rider -> rider.getPromoterId().equals(promoterId))
                .filter(rider -> artistId == null || rider.getArtistId().equals(artistId)).toList();
        return new PageResult<>(found.stream().skip(page.offset()).limit(page.size()).toList(), page, found.size());
    }

    @Override
    public Optional<Rider> findLatestPublished(ArtistId artistId, PromoterId promoterId) {
        return saved.values().stream().filter(rider -> rider.getArtistId().equals(artistId) && rider.getPromoterId().equals(promoterId))
                .filter(rider -> rider.getStatus() == RiderStatus.PUBLISHED && !rider.isArchived()).max(Comparator.comparing(Rider::getUpdatedAt));
    }
}
