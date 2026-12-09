package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.application.event.UserFollowedEvent;
import com.gresk.modules.social.domain.exception.FollowRequestNotFoundException;
import com.gresk.modules.social.domain.model.FollowRequest;
import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AcceptFollowRequestService {

    private final FollowRequestRepository followRequestRepository;
    private final UserFollowRepository userFollowRepository;
    private final ApplicationEventPublisher eventPublisher;

    public void execute(UserId targetId, UserId requesterId) {
        FollowRequest request = followRequestRepository.find(requesterId, targetId)
                .filter(FollowRequest::isPending)
                .orElseThrow(() -> new FollowRequestNotFoundException(
                        "No pending follow request from " + requesterId + " to " + targetId));

        request.accept();
        followRequestRepository.save(request);
        userFollowRepository.follow(requesterId, targetId);
        eventPublisher.publishEvent(new UserFollowedEvent(this, requesterId.value(), targetId.value()));
    }
}
