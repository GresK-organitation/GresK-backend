package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.application.port.in.FollowTastemakerUseCase;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerFollowerRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class FollowTastemakerService implements FollowTastemakerUseCase {

    private final TastemakerFollowerRepository followers;
    private final TastemakerAccess access;

    @Override
    public void execute(UUID tastemakerId, UUID userId) {
        TastemakerProfile tastemaker = access.find(tastemakerId);
        TastemakerAccess.requireActive(tastemaker);
        followers.follow(tastemaker.getId(), UserId.of(userId));
    }
}
