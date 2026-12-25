package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.application.dto.FoundUser;
import com.gresk.modules.social.application.port.in.SearchUsersUseCase;
import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.social.domain.port.out.UserPrivacyRepository;
import com.gresk.modules.user.api.UserApi;
import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchUsersService implements SearchUsersUseCase {

    private final UserApi users;
    private final UserFollowRepository follows;
    private final FollowRequestRepository requests;
    private final UserPrivacyRepository privacy;

    @Override
    public List<FoundUser> execute(UUID viewerId, String text, PageQuery page) {
        List<UserView> found = users.search(text, page).stream().filter(user -> !user.id().equals(viewerId)).toList();
        if (found.isEmpty()) return List.of();

        UserId viewer = UserId.of(viewerId);
        List<UserId> ids = found.stream().map(user -> UserId.of(user.id())).toList();
        Set<UserId> followed = follows.findFollowedAmong(viewer, ids);
        Set<UserId> requested = requests.findPendingTargets(viewer, ids);
        Set<UserId> hidden = privacy.findPrivateAmong(ids);
        return found.stream().map(user -> {
            UserId id = UserId.of(user.id());
            boolean following = followed.contains(id);
            return new FoundUser(user, hidden.contains(id), following, !following && requested.contains(id));
        }).toList();
    }
}
