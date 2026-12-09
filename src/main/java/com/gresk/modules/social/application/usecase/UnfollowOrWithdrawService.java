package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cubre "dejar de seguir" y "retirar una solicitud enviada" con una sola
 * operación: quita lo que exista (follow activo o solicitud PENDING), o no
 * hace nada si no hay ninguna relación (idempotente).
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UnfollowOrWithdrawService {

    private final UserFollowRepository userFollowRepository;
    private final FollowRequestRepository followRequestRepository;

    public void execute(UserId actorId, UserId otherUserId) {
        if (userFollowRepository.isFollowing(actorId, otherUserId)) {
            userFollowRepository.unfollow(actorId, otherUserId);
            return;
        }

        followRequestRepository.find(actorId, otherUserId)
                .filter(request -> request.isPending())
                .ifPresent(request -> followRequestRepository.delete(actorId, otherUserId));
    }
}
