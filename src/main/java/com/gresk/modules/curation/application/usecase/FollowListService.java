package com.gresk.modules.curation.application.usecase;

import com.gresk.modules.curation.application.port.in.FollowListUseCase;
import com.gresk.modules.curation.domain.port.out.ListFollowerRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class FollowListService implements FollowListUseCase {

    private final ListFollowerRepository followers;
    private final CuratedListAccess access;

    @Override
    public void execute(UUID listId, UUID userId) {
        followers.follow(access.visible(listId, userId).getId(), UserId.of(userId));
    }
}
