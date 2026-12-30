package com.gresk.support;

import com.gresk.modules.user.api.UserApi;
import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.PageQuery;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Perfiles de fans en memoria, para los tests de los casos de uso que los leen. */
public class FakeUsers implements UserApi {

    private final Map<UUID, UserView> users = new LinkedHashMap<>();

    public UUID add(String name) {
        UUID id = UUID.randomUUID();
        users.put(id, new UserView(id, name, "Madrid", "avatar", Set.of(), Instant.EPOCH));
        return id;
    }

    @Override
    public Optional<UserView> find(UUID userId) {
        return Optional.ofNullable(users.get(userId));
    }

    @Override
    public UserView get(UUID userId) {
        return find(userId).orElseThrow();
    }

    @Override
    public List<UserView> findAll(Collection<UUID> userIds) {
        return users.values().stream().filter(user -> userIds.contains(user.id())).toList();
    }

    @Override
    public boolean exists(UUID userId) {
        return users.containsKey(userId);
    }

    @Override
    public List<UserView> search(String text, PageQuery page) {
        return users.values().stream().filter(user -> user.name().contains(text)).skip(page.offset()).limit(page.size()).toList();
    }

    @Override
    public void addPoints(UUID userId, int points) {
        throw new UnsupportedOperationException();
    }
}
