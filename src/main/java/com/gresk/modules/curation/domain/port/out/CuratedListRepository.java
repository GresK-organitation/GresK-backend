package com.gresk.modules.curation.domain.port.out;

import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.model.CuratedListId;

import java.util.List;
import java.util.Optional;

public interface CuratedListRepository {
    CuratedList save(CuratedList list);
    Optional<CuratedList> findById(CuratedListId id);
    PageResult<CuratedList> findAll(CuratedListFilter filter, PageQuery page);
    void deleteById(CuratedListId id);
}
