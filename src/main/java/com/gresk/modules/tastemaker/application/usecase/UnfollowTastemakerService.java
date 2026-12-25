package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.application.port.in.UnfollowTastemakerUseCase;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerFollowerRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UnfollowTastemakerService implements UnfollowTastemakerUseCase {

    private final TastemakerFollowerRepository followers;

    @Override
    public void execute(UUID tastemakerId, UUID userId) {
        followers.unfollow(TastemakerId.of(tastemakerId), UserId.of(userId));
    }
}
