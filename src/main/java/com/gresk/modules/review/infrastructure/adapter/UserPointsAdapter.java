package com.gresk.modules.review.infrastructure.adapter;

import com.gresk.modules.review.domain.port.out.UserPointsPort;
import com.gresk.modules.user.api.UserApi;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserPointsAdapter implements UserPointsPort {

    private final UserApi users;

    @Override
    public void addPoints(UserId userId, int points) {
        users.addPoints(userId.value(), points);
    }
}
