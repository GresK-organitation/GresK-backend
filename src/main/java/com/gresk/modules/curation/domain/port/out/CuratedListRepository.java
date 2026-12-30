package com.gresk.modules.curation.domain.port.out;

import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.model.CuratedListId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;

import java.util.Optional;
import java.util.Set;

/** Las listas con sus elementos, ordenados por posición. */
public interface CuratedListRepository {

    CuratedList save(CuratedList list);

    Optional<CuratedList> findById(CuratedListId id);

    /** Las de una persona, la más nueva primero. */
    PageResult<CuratedList> findByOwner(UserId ownerId, PageQuery page);

    /** Las públicas, la más nueva primero, sin contar las de {@code hiddenOwners}. */
    PageResult<CuratedList> findPublic(Set<UserId> hiddenOwners, PageQuery page);

    /** Quién tiene listas públicas. */
    Set<UserId> findPublicOwners();

    /**
     * Las que sigue una persona, la última seguida primero. De las ajenas, solo las que siguen siendo públicas y no son de
     * {@code hiddenOwners}.
     */
    PageResult<CuratedList> findFollowedBy(UserId userId, Set<UserId> hiddenOwners, PageQuery page);

    /** De quién son las listas que sigue una persona. */
    Set<UserId> findOwnersFollowedBy(UserId userId);

    void delete(CuratedListId id);
}
