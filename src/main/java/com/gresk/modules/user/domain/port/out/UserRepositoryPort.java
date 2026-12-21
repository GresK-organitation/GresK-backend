package com.gresk.modules.user.domain.port.out;

import com.gresk.modules.user.domain.model.User;
import com.gresk.shared.domain.id.UserId;

import java.util.Optional;

public interface UserRepositoryPort {
    Optional<User> findById(UserId id);

    User save(User user);
}
