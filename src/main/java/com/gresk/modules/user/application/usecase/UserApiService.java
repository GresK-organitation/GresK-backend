package com.gresk.modules.user.application.usecase;

import com.gresk.modules.user.api.UserApi;
import com.gresk.modules.user.api.UserView;
import com.gresk.modules.user.domain.exception.UserNotFoundException;
import com.gresk.modules.user.domain.model.User;
import com.gresk.modules.user.domain.port.out.UserRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserApiService implements UserApi {

    private final UserRepository users;

    @Override
    public Optional<UserView> find(UUID userId) {
        return users.findById(UserId.of(userId)).map(UserApiService::toView);
    }

    @Override
    public UserView get(UUID userId) {
        return toView(load(userId));
    }

    @Override
    public List<UserView> findAll(Collection<UUID> userIds) {
        return users.findAllById(userIds.stream().map(UserId::of).toList()).stream().map(UserApiService::toView).toList();
    }

    @Override
    public boolean exists(UUID userId) {
        return users.existsById(UserId.of(userId));
    }

    @Override
    public List<UserView> search(String text, PageQuery page) {
        return users.search(text, page).stream().map(UserApiService::toView).toList();
    }

    @Override
    @Transactional
    public void addPoints(UUID userId, int points) {
        User user = load(userId);
        user.addPoints(points);
        users.save(user);
    }

    private User load(UUID userId) {
        UserId id = UserId.of(userId);
        return users.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    private static UserView toView(User user) {
        return new UserView(user.getId().value(), user.getName().value(), user.getCity().value(), user.getAvatarAssetId().value(),
                user.getMusicGenres(), user.getCreatedAt());
    }
}
