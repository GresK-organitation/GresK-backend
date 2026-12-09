package com.gresk.modules.social.domain.port.out;

import com.gresk.modules.social.domain.model.FollowRequest;
import com.gresk.modules.user.domain.model.UserId;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

public interface FollowRequestRepository {
    FollowRequest save(FollowRequest request);
    Optional<FollowRequest> find(UserId requesterId, UserId targetId);
    List<FollowRequest> findPendingIncoming(UserId targetId, PageRequest pageRequest);
    long countPendingIncoming(UserId targetId);

    /** Retira una solicitud (borrado físico) — usado al cancelar una solicitud PENDING propia. */
    void delete(UserId requesterId, UserId targetId);
}
