package com.gresk.modules.logistics.infrastructure.persistence.adapter;

import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.RoomingListId;
import com.gresk.modules.logistics.domain.model.TourId;
import com.gresk.modules.logistics.domain.port.out.RoomingListRepository;
import com.gresk.modules.logistics.infrastructure.persistence.entity.RoomingListEntity;
import com.gresk.modules.logistics.infrastructure.persistence.mapper.RoomingListEntityMapper;
import com.gresk.modules.logistics.infrastructure.persistence.repository.RoomingListJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomingListPersistenceAdapter implements RoomingListRepository {

    private static final Sort BY_CHECK_IN = Sort.by("checkInDate", "id");

    private final RoomingListJpaRepository jpa;
    private final RoomingListEntityMapper mapper;

    @Override
    @Transactional
    public RoomingList save(RoomingList roomingList) {
        RoomingListEntity changed = mapper.toEntity(roomingList);
        RoomingListEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<RoomingList> findById(RoomingListId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public PageResult<RoomingList> findPageByTour(TourId tourId, PromoterId promoterId, PageQuery page) {
        return Pages.toResult(jpa.findByTourIdAndPromoterId(tourId.value(), promoterId.value(), Pages.toPageable(page, BY_CHECK_IN)), page,
                mapper::toDomain);
    }

    @Override
    public List<RoomingList> findByTour(TourId tourId, PromoterId promoterId) {
        return jpa.findByTourIdAndPromoterId(tourId.value(), promoterId.value(), BY_CHECK_IN).stream().map(mapper::toDomain).toList();
    }
}
