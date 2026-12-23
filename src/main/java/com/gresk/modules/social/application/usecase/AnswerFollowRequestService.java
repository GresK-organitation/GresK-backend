package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.api.event.UserFollowedEvent;
import com.gresk.modules.social.application.port.in.AcceptFollowRequestUseCase;
import com.gresk.modules.social.application.port.in.RejectFollowRequestUseCase;
import com.gresk.modules.social.domain.exception.FollowRequestNotFoundException;
import com.gresk.modules.social.domain.model.FollowRequest;
import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AnswerFollowRequestService implements AcceptFollowRequestUseCase, RejectFollowRequestUseCase {

    private final FollowRequestRepository requests;
    private final UserFollowRepository follows;
    private final ApplicationEventPublisher events;

    @Override
    public void accept(UUID targetId, UUID requesterId) {
        FollowRequest request = find(targetId, requesterId);
        request.accept();
        requests.save(request);
        if (follows.follow(request.getRequesterId(), request.getTargetId())) {
            events.publishEvent(new UserFollowedEvent(requesterId, targetId));
        }
    }

    @Override
    public void reject(UUID targetId, UUID requesterId) {
        FollowRequest request = find(targetId, requesterId);
        request.reject();
        requests.save(request);
    }

    private FollowRequest find(UUID targetId, UUID requesterId) {
        return requests.find(UserId.of(requesterId), UserId.of(targetId)).orElseThrow(FollowRequestNotFoundException::new);
    }
}
