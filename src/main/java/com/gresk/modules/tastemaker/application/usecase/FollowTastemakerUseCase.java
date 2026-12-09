package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.domain.exception.TastemakerForbiddenException;
import com.gresk.modules.tastemaker.domain.exception.TastemakerNotFoundException;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerFollowerRepository;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FollowTastemakerUseCase {

    private final TastemakerRepository tastemakerRepository;
    private final TastemakerFollowerRepository followerRepository;

    @Transactional
    public void execute(String tastemakerId, String userId) {
        TastemakerId id = TastemakerId.of(tastemakerId);
        TastemakerProfile profile = tastemakerRepository.findById(id)
                .orElseThrow(() -> new TastemakerNotFoundException("Tastemaker not found: " + tastemakerId));
        if (!profile.isActive()) {
            throw new TastemakerForbiddenException("Este tastemaker ya no está activo");
        }
        followerRepository.follow(id, UserId.from(userId));
    }
}
