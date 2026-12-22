package com.gresk.modules.user.application.usecase;

import com.gresk.modules.user.domain.model.User;
import com.gresk.modules.user.domain.port.out.UserRepository;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.Email;
import com.gresk.shared.domain.valueobject.Name;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

class InMemoryUsers implements UserRepository {

    private final Map<UserId, User> byId = new LinkedHashMap<>();
    RuntimeException saveFailure;

    User given(String name) {
        User user = User.create(AccountId.generate(), Email.of("fan@example.com"), Name.of(name), Description.of(null),
                City.of("Barcelona"), AssetId.of(null), Set.of(MusicGenre.ROCK));
        save(user);
        return user;
    }

    @Override
    public Optional<User> findById(UserId id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public List<User> findAllById(Collection<UserId> ids) {
        return ids.stream().map(byId::get).filter(Objects::nonNull).toList();
    }

    @Override
    public boolean existsById(UserId id) {
        return byId.containsKey(id);
    }

    @Override
    public List<User> search(String text, PageQuery page) {
        return byId.values().stream().filter(user -> user.getName().value().contains(text)).limit(page.size()).toList();
    }

    @Override
    public void save(User user) {
        if (saveFailure != null) throw saveFailure;
        byId.put(user.getId(), user);
    }
}
