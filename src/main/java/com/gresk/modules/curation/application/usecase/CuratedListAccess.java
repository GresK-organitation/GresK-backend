package com.gresk.modules.curation.application.usecase;

import com.gresk.modules.curation.domain.exception.CuratedListForbiddenException;
import com.gresk.modules.curation.domain.exception.CuratedListNotFoundException;
import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.model.CuratedListId;
import com.gresk.modules.curation.domain.port.out.CuratedListRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Quién puede ver y cambiar una lista. */
@Component
@RequiredArgsConstructor
class CuratedListAccess {

    private final CuratedListRepository lists;

    CuratedList owned(UUID listId, UUID userId) {
        CuratedList list = find(listId);
        if (!list.belongsTo(UserId.of(userId))) throw new CuratedListForbiddenException();
        return list;
    }

    CuratedList visible(UUID listId, UUID viewerId) {
        CuratedList list = find(listId);
        if (!canSee(list, viewerId)) throw new CuratedListForbiddenException();
        return list;
    }

    private static boolean canSee(CuratedList list, UUID viewerId) {
        return list.belongsTo(UserId.of(viewerId)) || list.isPublic();
    }

    private CuratedList find(UUID listId) {
        return lists.findById(CuratedListId.of(listId)).orElseThrow(CuratedListNotFoundException::new);
    }
}
