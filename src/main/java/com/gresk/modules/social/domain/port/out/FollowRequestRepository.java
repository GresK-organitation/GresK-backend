package com.gresk.modules.social.domain.port.out;

import com.gresk.modules.social.domain.model.FollowRequest;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

/** Solicitudes para seguir cuentas privadas. */
public interface FollowRequestRepository {

    FollowRequest save(FollowRequest request);

    Optional<FollowRequest> find(UserId requesterId, UserId targetId);

    /** Las que esperan respuesta de una persona, la más reciente primero. */
    PageResult<FollowRequest> findPendingFor(UserId targetId, PageQuery page);

    /** A cuáles de esas personas se les ha pedido y aún no han contestado. */
    Set<UserId> findPendingTargets(UserId requesterId, Collection<UserId> targetIds);

    /** Retira la solicitud si aún está pendiente. */
    void deletePending(UserId requesterId, UserId targetId);
}
