package com.gresk.modules.social.infrastructure.persistence.mapper;

import com.gresk.modules.social.domain.model.FollowRequest;
import com.gresk.modules.social.domain.model.FollowRequestId;
import com.gresk.modules.social.domain.model.valueobject.FollowRequestStatus;
import com.gresk.modules.social.infrastructure.persistence.entity.FollowRequestEntity;
import com.gresk.modules.user.domain.model.UserId;
import org.springframework.stereotype.Component;

@Component
public class FollowRequestMapper {

    public FollowRequest toDomain(FollowRequestEntity e) {
        return FollowRequest.reconstitute(
                FollowRequestId.of(e.getId()),
                UserId.of(e.getRequesterId()),
                UserId.of(e.getTargetId()),
                FollowRequestStatus.valueOf(e.getStatus()),
                e.getCreatedAt(),
                e.getRespondedAt()
        );
    }

    public FollowRequestEntity toEntity(FollowRequest r) {
        return FollowRequestEntity.builder()
                .id(r.getId().value())
                .requesterId(r.getRequesterId().value())
                .targetId(r.getTargetId().value())
                .status(r.getStatus().name())
                .createdAt(r.getCreatedAt())
                .respondedAt(r.getRespondedAt())
                .build();
    }
}
