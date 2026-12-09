package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.domain.exception.PrivateAccountException;
import com.gresk.modules.social.domain.model.UserSummary;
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
public class ListFollowingService {

    private final UserFollowRepository userFollowRepository;
    private final UserPrivacyRepository userPrivacyRepository;
    private final UserDirectoryPort userDirectoryPort;

    public List<UserSummary> execute(UserId viewerId, UserId targetId, int page, int size) {
        requireVisible(viewerId, targetId);
        List<UserId> followingIds = userFollowRepository.findFollowingIds(targetId, PageRequest.of(page, size));
        return userDirectoryPort.findSummaries(followingIds);
    }

    private void requireVisible(UserId viewerId, UserId targetId) {
        if (viewerId.equals(targetId)) {
            return;
        }
        if (userPrivacyRepository.isPrivate(targetId) && !userFollowRepository.isFollowing(viewerId, targetId)) {
            throw new PrivateAccountException("This account is private: " + targetId);
        }
    }
}
