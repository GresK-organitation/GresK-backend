package com.gresk.modules.curation.infrastructure.persistence.adapter;

import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.model.CuratedListId;
import com.gresk.modules.curation.domain.model.ListVisibility;
import com.gresk.modules.curation.domain.port.out.CuratedListRepository;
import com.gresk.modules.curation.infrastructure.persistence.entity.CuratedListEntity;
import com.gresk.modules.curation.infrastructure.persistence.mapper.CuratedListEntityMapper;
import com.gresk.modules.curation.infrastructure.persistence.repository.CuratedListJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CuratedListPersistenceAdapter implements CuratedListRepository {

    private static final Sort LATEST_FIRST = Sort.by("createdAt", "id").descending();

    private final CuratedListJpaRepository jpa;
    private final CuratedListEntityMapper mapper;

    @Override
    @Transactional
    public CuratedList save(CuratedList list) {
        CuratedListEntity changed = mapper.toEntity(list);
        CuratedListEntity saved = jpa.findById(changed.getId()).orElse(changed);
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(jpa.save(saved));
    }

    @Override
    public Optional<CuratedList> findById(CuratedListId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public PageResult<CuratedList> findByOwner(UserId ownerId, PageQuery page) {
        return Pages.toResult(jpa.findByOwnerId(ownerId.value(), Pages.toPageable(page, LATEST_FIRST)), page, mapper::toDomain);
    }

    @Override
    public PageResult<CuratedList> findPublic(Set<UserId> hiddenOwners, PageQuery page) {
        return Pages.toResult(jpa.findVisible(ListVisibility.PUBLIC, ids(hiddenOwners), Pages.toPageable(page, LATEST_FIRST)), page,
                mapper::toDomain);
    }

    @Override
    public PageResult<CuratedList> findFollowedBy(UserId userId, Set<UserId> hiddenOwners, PageQuery page) {
        return Pages.toResult(jpa.findFollowedBy(userId.value(), ids(hiddenOwners), Pages.toPageable(page)), page, mapper::toDomain);
    }

    @Override
    public Set<UserId> findPublicOwners() {
        return users(jpa.findOwners(ListVisibility.PUBLIC));
    }

    @Override
    public Set<UserId> findOwnersFollowedBy(UserId userId) {
        return users(jpa.findOwnersFollowedBy(userId.value()));
    }

    @Override
    @Transactional
    public void delete(CuratedListId id) {
        jpa.deleteById(id.value());
    }

    private static List<UUID> ids(Set<UserId> users) {
        return users.stream().map(UserId::value).toList();
    }

    private static Set<UserId> users(Set<UUID> ids) {
        return ids.stream().map(UserId::of).collect(Collectors.toSet());
    }
}
