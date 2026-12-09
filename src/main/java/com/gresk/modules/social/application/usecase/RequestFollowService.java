package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.application.dto.FollowOutcome;
import com.gresk.modules.social.application.event.FollowRequestedEvent;
import com.gresk.modules.social.application.event.UserFollowedEvent;
import com.gresk.modules.social.domain.exception.CannotFollowSelfException;
import com.gresk.modules.social.domain.exception.UserNotFoundException;
import com.gresk.modules.social.domain.model.FollowRequest;
import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.social.domain.port.out.UserDirectoryPort;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.social.domain.port.out.UserPrivacyRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RequestFollowService {

    private final UserFollowRepository userFollowRepository;
    private final FollowRequestRepository followRequestRepository;
    private final UserPrivacyRepository userPrivacyRepository;
    private final UserDirectoryPort userDirectoryPort;
    private final ApplicationEventPublisher eventPublisher;

    public FollowOutcome execute(UserId requesterId, UserId targetId) {
        if (requesterId.equals(targetId)) {
            throw new CannotFollowSelfException("A user cannot follow itself: " + requesterId);
        }
        if (!userDirectoryPort.existsById(targetId)) {
            throw new UserNotFoundException("User not found: " + targetId);
        }
        if (userFollowRepository.isFollowing(requesterId, targetId)) {
            return FollowOutcome.ALREADY_FOLLOWING;
        }

        if (!userPrivacyRepository.isPrivate(targetId)) {
            userFollowRepository.follow(requesterId, targetId);
            eventPublisher.publishEvent(new UserFollowedEvent(this, requesterId.value(), targetId.value()));
            return FollowOutcome.FOLLOWING;
        }

        var existing = followRequestRepository.find(requesterId, targetId);
        if (existing.isPresent() && existing.get().isPending()) {
            return FollowOutcome.ALREADY_PENDING;
        }

        FollowRequest request = existing.map(r -> {
            r.reactivate();
            return r;
        }).orElseGet(() -> FollowRequest.create(requesterId, targetId));
        followRequestRepository.save(request);

        eventPublisher.publishEvent(new FollowRequestedEvent(this, requesterId.value(), targetId.value()));
        return FollowOutcome.REQUEST_PENDING;
    }
}
