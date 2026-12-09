package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerFollowerRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListFollowedTastemakersUseCase {

    private final TastemakerFollowerRepository followerRepository;

    @Transactional(readOnly = true)
    public List<TastemakerId> execute(String userId, int page, int size) {
        return followerRepository.findFollowedTastemakerIds(UserId.from(userId), PageRequest.of(page, size));
    }
}
