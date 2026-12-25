package com.gresk.modules.logistics.infrastructure.persistence.adapter;

import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.modules.logistics.domain.model.CrewMemberId;
import com.gresk.modules.logistics.domain.port.out.CrewMemberRepository;
import com.gresk.modules.logistics.infrastructure.persistence.entity.CrewMemberEntity;
import com.gresk.modules.logistics.infrastructure.persistence.mapper.CrewMemberEntityMapper;
import com.gresk.modules.logistics.infrastructure.persistence.repository.CrewMemberJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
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
public class CrewMemberPersistenceAdapter implements CrewMemberRepository {

    private static final Sort BY_NAME = Sort.by("name", "id");

    private final CrewMemberJpaRepository jpa;
    private final CrewMemberEntityMapper mapper;

    @Override
    @Transactional
    public CrewMember save(CrewMember crewMember) {
        CrewMemberEntity changed = mapper.toEntity(crewMember);
        CrewMemberEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<CrewMember> findById(CrewMemberId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public List<CrewMember> findAllById(Collection<CrewMemberId> ids, PromoterId promoterId) {
        return ids.isEmpty() ? List.of() : jpa.findByIdInAndPromoterId(ids.stream().map(CrewMemberId::value).toList(), promoterId.value())
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public PageResult<CrewMember> findPage(PromoterId promoterId, boolean activeOnly, PageQuery page) {
        Pageable pageable = Pages.toPageable(page, BY_NAME);
        Page<CrewMemberEntity> found = activeOnly
                ? jpa.findByPromoterIdAndActiveTrue(promoterId.value(), pageable)
                : jpa.findByPromoterId(promoterId.value(), pageable);
        return Pages.toResult(found, page, mapper::toDomain);
    }
}
