package com.gresk.modules.rider.infrastructure.persistence.adapter;

import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.model.RiderStatus;
import com.gresk.modules.rider.domain.port.out.RiderRepository;
import com.gresk.modules.rider.infrastructure.persistence.entity.RiderEntity;
import com.gresk.modules.rider.infrastructure.persistence.mapper.RiderEntityMapper;
import com.gresk.modules.rider.infrastructure.persistence.repository.RiderJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.RiderId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RiderPersistenceAdapter implements RiderRepository {

    private static final Sort LAST_UPDATED_FIRST = Sort.by(Sort.Direction.DESC, "updatedAt", "id");

    private final RiderJpaRepository jpa;
    private final RiderEntityMapper mapper;

    @Override
    @Transactional
    public Rider save(Rider rider) {
        RiderEntity changed = mapper.toEntity(rider);
        RiderEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Rider> findById(RiderId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<Rider> findByIdAndPromoter(RiderId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public List<Rider> findAllByPromoter(Collection<RiderId> ids, PromoterId promoterId) {
        return jpa.findByIdInAndPromoterId(ids.stream().map(RiderId::value).toList(), promoterId.value()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public PageResult<Rider> findPage(PromoterId promoterId, ArtistId artistId, PageQuery page) {
        Pageable pageable = Pages.toPageable(page, LAST_UPDATED_FIRST);
        Page<RiderEntity> found = artistId == null
                ? jpa.findByPromoterId(promoterId.value(), pageable)
                : jpa.findByPromoterIdAndArtistId(promoterId.value(), artistId.value(), pageable);
        return Pages.toResult(found, page, mapper::toDomain);
    }

    @Override
    public Optional<Rider> findLatestPublished(ArtistId artistId, PromoterId promoterId) {
        return jpa.findFirstByArtistIdAndPromoterIdAndStatusAndArchivedFalseOrderByUpdatedAtDescIdDesc(
                artistId.value(), promoterId.value(), RiderStatus.PUBLISHED).map(mapper::toDomain);
    }
}
