package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerFollowerRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UnfollowTastemakerUseCase {

    private final TastemakerFollowerRepository followerRepository;

    @Transactional
    public void execute(String tastemakerId, String userId) {
        followerRepository.unfollow(TastemakerId.of(tastemakerId), UserId.from(userId));
    }
}
