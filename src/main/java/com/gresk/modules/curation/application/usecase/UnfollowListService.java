package com.gresk.modules.curation.application.usecase;

import com.gresk.modules.curation.application.port.in.UnfollowListUseCase;
import com.gresk.modules.curation.domain.model.CuratedListId;
import com.gresk.modules.curation.domain.port.out.ListFollowerRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UnfollowListService implements UnfollowListUseCase {

    private final ListFollowerRepository followers;

    @Override
    public void execute(UUID listId, UUID userId) {
        followers.unfollow(CuratedListId.of(listId), UserId.of(userId));
    }
}
