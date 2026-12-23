package com.gresk.modules.social.infrastructure.persistence.mapper;

import com.gresk.modules.social.domain.model.FollowRequest;
import com.gresk.modules.social.domain.model.FollowRequestId;
import com.gresk.modules.social.infrastructure.persistence.entity.FollowRequestEntity;
import com.gresk.shared.domain.id.UserId;
import org.springframework.stereotype.Component;

@Component
public class FollowRequestEntityMapper {

    public FollowRequest toDomain(FollowRequestEntity entity) {
        return new FollowRequest(new FollowRequestId(entity.getId()), UserId.of(entity.getRequesterId()), UserId.of(entity.getTargetId()),
                entity.getStatus(), entity.getRequestedAt(), entity.getRespondedAt());
    }

    public FollowRequestEntity toEntity(FollowRequest request) {
        return FollowRequestEntity.builder()
                .id(request.getId().value())
                .requesterId(request.getRequesterId().value())
                .targetId(request.getTargetId().value())
                .status(request.getStatus())
                .requestedAt(request.getRequestedAt())
                .respondedAt(request.getRespondedAt())
                .build();
    }
}
