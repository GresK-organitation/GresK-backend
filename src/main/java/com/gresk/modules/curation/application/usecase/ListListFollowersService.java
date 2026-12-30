package com.gresk.modules.curation.application.usecase;

import com.gresk.modules.curation.application.port.in.ListListFollowersUseCase;
import com.gresk.modules.curation.domain.port.out.ListFollowerRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListListFollowersService implements ListListFollowersUseCase {

    private final ListFollowerRepository followers;
    private final CuratedListAccess access;

    @Override
    public PageResult<UserId> execute(UUID listId, UUID viewerId, PageQuery page) {
        return followers.findFollowers(access.visible(listId, viewerId).getId(), page);
    }
}
