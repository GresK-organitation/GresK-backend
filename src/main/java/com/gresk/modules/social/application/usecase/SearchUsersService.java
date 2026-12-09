package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.application.dto.UserSearchResultView;
import com.gresk.modules.social.domain.model.UserSummary;
import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.social.domain.port.out.UserDirectoryPort;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.social.domain.port.out.UserPrivacyRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchUsersService {

    private final UserDirectoryPort userDirectoryPort;
    private final UserFollowRepository userFollowRepository;
    private final FollowRequestRepository followRequestRepository;
    private final UserPrivacyRepository userPrivacyRepository;

    public List<UserSearchResultView> execute(UserId viewerId, String query, int page, int size) {
        return userDirectoryPort.search(query, PageRequest.of(page, size)).stream()
                .filter(u -> !u.id().equals(viewerId))
                .map(u -> toView(viewerId, u))
                .toList();
    }

    private UserSearchResultView toView(UserId viewerId, UserSummary summary) {
        boolean isFollowing = userFollowRepository.isFollowing(viewerId, summary.id());
        boolean hasPending = !isFollowing && followRequestRepository.find(viewerId, summary.id())
                .map(r -> r.isPending())
                .orElse(false);
        return new UserSearchResultView(summary, userPrivacyRepository.isPrivate(summary.id()), isFollowing, hasPending);
    }
}
