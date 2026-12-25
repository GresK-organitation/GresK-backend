package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.application.port.in.ListFollowersUseCase;
import com.gresk.modules.social.application.port.in.ListFollowingUseCase;
import com.gresk.modules.social.domain.exception.PrivateAccountException;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.user.api.UserView;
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
public class ListFollowsService implements ListFollowersUseCase, ListFollowingUseCase {

    private final UserFollowRepository follows;
    private final AccountVisibility visibility;
    private final UserDirectory directory;

    @Override
    public PageResult<UserView> followersOf(UUID userId, UUID viewerId, PageQuery page) {
        return profiles(follows.findFollowers(requireVisible(userId, viewerId), page));
    }

    @Override
    public PageResult<UserView> followedBy(UUID userId, UUID viewerId, PageQuery page) {
        return profiles(follows.findFollowing(requireVisible(userId, viewerId), page));
    }

    private UserId requireVisible(UUID userId, UUID viewerId) {
        UserId owner = UserId.of(userId);
        if (!visibility.canSee(UserId.of(viewerId), owner)) throw new PrivateAccountException();
        return owner;
    }

    private PageResult<UserView> profiles(PageResult<UserId> page) {
        return page.map(directory.byId(page.content())::get);
    }
}
