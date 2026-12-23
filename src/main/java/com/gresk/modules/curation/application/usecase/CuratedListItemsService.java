package com.gresk.modules.curation.application.usecase;

import com.gresk.modules.curation.application.command.AddListItemCommand;
import com.gresk.modules.curation.application.command.ReorderListItemsCommand;
import com.gresk.modules.curation.application.port.in.AddListItemUseCase;
import com.gresk.modules.curation.application.port.in.RemoveListItemUseCase;
import com.gresk.modules.curation.application.port.in.ReorderListItemsUseCase;
import com.gresk.modules.curation.domain.exception.ReferencedEntryNotFoundException;
import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.model.CuratedListItemId;
import com.gresk.modules.curation.domain.port.out.CuratedListRepository;
import com.gresk.modules.journal.api.JournalApi;
import com.gresk.modules.review.api.ReviewApi;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.UserTurnPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Lo que hay en una lista y en qué orden. Los cambios de una misma persona van de uno en uno para que ninguno se pierda. */
@Service
@RequiredArgsConstructor
@Transactional
public class CuratedListItemsService implements AddListItemUseCase, RemoveListItemUseCase, ReorderListItemsUseCase {

    private final CuratedListRepository lists;
    private final CuratedListAccess access;
    private final ReviewApi reviews;
    private final JournalApi journal;
    private final UserTurnPort turn;

    @Override
    public CuratedList execute(AddListItemCommand command) {
        CuratedList list = take(command.listId(), command.userId());
        if (!exists(command)) throw new ReferencedEntryNotFoundException();
        list.addItem(command.entryType(), command.entryId());
        return lists.save(list);
    }

    @Override
    public CuratedList execute(UUID listId, UUID userId, UUID itemId) {
        CuratedList list = take(listId, userId);
        list.removeItem(CuratedListItemId.of(itemId));
        return lists.save(list);
    }

    @Override
    public CuratedList execute(ReorderListItemsCommand command) {
        CuratedList list = take(command.listId(), command.userId());
        list.reorder(command.itemIds().stream().map(CuratedListItemId::of).toList());
        return lists.save(list);
    }

    private CuratedList take(UUID listId, UUID userId) {
        turn.take("curation", UserId.of(userId));
        return access.owned(listId, userId);
    }

    private boolean exists(AddListItemCommand command) {
        return switch (command.entryType()) {
            case VERIFIED_REVIEW -> reviews.exists(command.entryId());
            case JOURNAL_ENTRY -> journal.isVisibleTo(command.entryId(), command.userId());
        };
    }
}
