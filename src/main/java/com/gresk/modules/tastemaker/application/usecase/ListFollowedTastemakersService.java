package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.application.port.in.ListFollowedTastemakersUseCase;
import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerFollowerRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListFollowedTastemakersService implements ListFollowedTastemakersUseCase {

    private final TastemakerFollowerRepository followers;

    @Override
    public PageResult<TastemakerId> execute(UUID userId, PageQuery page) {
        return followers.findFollowed(UserId.of(userId), page);
    }
}
