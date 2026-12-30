package com.gresk.modules.user.domain.port.out;

import com.gresk.modules.user.domain.model.User;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.UserId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Perfiles de fans. */
public interface UserRepository {

    Optional<User> findById(UserId id);

    /** Los que existan, sin un orden concreto. */
    List<User> findAllById(Collection<UserId> ids);

    boolean existsById(UserId id);

    /** Por nombre o ciudad, sin distinguir mayúsculas y por orden alfabético. */
    List<User> search(String text, PageQuery page);

    void save(User user);
}
