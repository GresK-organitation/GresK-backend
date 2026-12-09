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
public class ListTastemakerFollowersUseCase {

    private final TastemakerFollowerRepository followerRepository;

    @Transactional(readOnly = true)
    public List<UserId> execute(String tastemakerId, int page, int size) {
        return followerRepository.findFollowerUserIds(TastemakerId.of(tastemakerId), PageRequest.of(page, size));
    }

    @Transactional(readOnly = true)
    public long count(String tastemakerId) {
        return followerRepository.countFollowers(TastemakerId.of(tastemakerId));
    }
}
