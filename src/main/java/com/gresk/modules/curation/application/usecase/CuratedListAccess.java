package com.gresk.modules.curation.application.usecase;

import com.gresk.modules.curation.domain.exception.CuratedListNotFoundException;
import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.model.CuratedListId;
import com.gresk.modules.curation.domain.port.out.CuratedListRepository;
import com.gresk.modules.social.api.SocialApi;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Quién puede ver y cambiar una lista. Una ajena que no se puede ver responde igual que si no existiera. */
@Component
@RequiredArgsConstructor
class CuratedListAccess {

    private final CuratedListRepository lists;
    private final SocialApi social;

    CuratedList owned(UUID listId, UUID userId) {
        CuratedList list = find(listId);
        if (!list.belongsTo(UserId.of(userId))) throw new CuratedListNotFoundException();
        return list;
    }

    CuratedList visible(UUID listId, UUID viewerId) {
        CuratedList list = find(listId);
        if (!canSee(list, viewerId)) throw new CuratedListNotFoundException();
        return list;
    }

    private boolean canSee(CuratedList list, UUID viewerId) {
        return list.belongsTo(UserId.of(viewerId)) || (list.isPublic() && social.canSeeActivityOf(viewerId, list.getOwnerId().value()));
    }

    /** De esas personas, las que no le dejan ver sus listas públicas. */
    Set<UserId> hiddenAmong(Set<UserId> owners, UUID viewerId) {
        return social.findHiddenFrom(viewerId, owners.stream().map(UserId::value).toList()).stream().map(UserId::of).collect(Collectors.toSet());
    }

    private CuratedList find(UUID listId) {
        return lists.findById(CuratedListId.of(listId)).orElseThrow(CuratedListNotFoundException::new);
    }
}
