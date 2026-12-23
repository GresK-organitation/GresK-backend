package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.api.event.FollowRequestedEvent;
import com.gresk.modules.social.api.event.UserFollowedEvent;
import com.gresk.modules.social.application.dto.FollowOutcome;
import com.gresk.modules.social.application.port.in.RequestFollowUseCase;
import com.gresk.modules.social.domain.exception.CannotFollowSelfException;
import com.gresk.modules.social.domain.exception.UserNotFoundException;
import com.gresk.modules.social.domain.model.FollowRequest;
import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.social.domain.port.out.UserPrivacyRepository;
import com.gresk.modules.user.api.UserApi;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.UserTurnPort;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RequestFollowService implements RequestFollowUseCase {

    private final UserTurnPort turn;
    private final UserApi users;
    private final UserFollowRepository follows;
    private final FollowRequestRepository requests;
    private final UserPrivacyRepository privacy;
    private final ApplicationEventPublisher events;

    @Override
    public FollowOutcome execute(UUID requesterId, UUID targetId) {
        UserId requester = UserId.of(requesterId);
        UserId target = UserId.of(targetId);
        if (requester.equals(target)) throw new CannotFollowSelfException();
        if (!users.exists(targetId)) throw new UserNotFoundException();

        // Dos toques seguidos en «Seguir» van uno detrás de otro.
        turn.take("social", requester);
        if (follows.isFollowing(requester, target)) return FollowOutcome.ALREADY_FOLLOWING;
        return privacy.isPrivate(target) ? ask(requester, target) : follow(requester, target);
    }

    private FollowOutcome follow(UserId requester, UserId target) {
        // Si se lo había pedido cuando la cuenta era privada, ya no hace falta que conteste.
        requests.deletePending(requester, target);
        follows.follow(requester, target);
        events.publishEvent(new UserFollowedEvent(requester.value(), target.value()));
        return FollowOutcome.FOLLOWING;
    }

    private FollowOutcome ask(UserId requester, UserId target) {
        Optional<FollowRequest> previous = requests.find(requester, target);
        if (previous.filter(FollowRequest::isPending).isPresent()) return FollowOutcome.ALREADY_PENDING;
        previous.ifPresent(FollowRequest::reopen);
        requests.save(previous.orElseGet(() -> FollowRequest.create(requester, target)));
        events.publishEvent(new FollowRequestedEvent(requester.value(), target.value()));
        return FollowOutcome.REQUEST_PENDING;
    }
}
