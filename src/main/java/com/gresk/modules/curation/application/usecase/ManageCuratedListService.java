package com.gresk.modules.curation.application.usecase;

import com.gresk.modules.curation.application.command.CreateCuratedListCommand;
import com.gresk.modules.curation.application.command.UpdateCuratedListCommand;
import com.gresk.modules.curation.application.port.in.CreateCuratedListUseCase;
import com.gresk.modules.curation.application.port.in.DeleteCuratedListUseCase;
import com.gresk.modules.curation.application.port.in.UpdateCuratedListUseCase;
import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.port.out.CuratedListRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ManageCuratedListService implements CreateCuratedListUseCase, UpdateCuratedListUseCase, DeleteCuratedListUseCase {

    private final CuratedListRepository lists;
    private final CuratedListAccess access;

    @Override
    public CuratedList execute(CreateCuratedListCommand command) {
        return lists.save(CuratedList.create(UserId.of(command.ownerId()), command.title(), command.description(), command.visibility()));
    }

    @Override
    public CuratedList execute(UpdateCuratedListCommand command) {
        CuratedList list = access.owned(command.listId(), command.userId());
        list.rename(command.title(), command.description());
        list.changeVisibility(command.visibility());
        return lists.save(list);
    }

    @Override
    public void execute(UUID listId, UUID userId) {
        lists.delete(access.owned(listId, userId).getId());
    }
}
