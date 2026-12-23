package com.gresk.modules.curation.domain.port.out;

import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.model.CuratedListId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;

import java.util.Optional;

/** Las listas con sus elementos, ordenados por posición. */
public interface CuratedListRepository {

    CuratedList save(CuratedList list);

    Optional<CuratedList> findById(CuratedListId id);

    /** Las de una persona, la más nueva primero. */
    PageResult<CuratedList> findByOwner(UserId ownerId, PageQuery page);

    /** Las públicas, la más nueva primero. */
    PageResult<CuratedList> findPublic(PageQuery page);

    /** Las que sigue una persona, la última seguida primero. */
    PageResult<CuratedList> findFollowedBy(UserId userId, PageQuery page);

    void delete(CuratedListId id);
}
