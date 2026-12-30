package com.gresk.support;

import com.gresk.modules.social.api.SocialApi;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Quién sigue a quién y qué cuentas son privadas, en memoria. */
public class FakeSocial implements SocialApi {

    private final Map<UUID, List<UUID>> following = new HashMap<>();
    private final Set<UUID> privateAccounts = new HashSet<>();

    public void follow(UUID follower, UUID followee) {
        following.computeIfAbsent(follower, id -> new ArrayList<>()).add(followee);
    }

    public void makePrivate(UUID user) {
        privateAccounts.add(user);
    }

    @Override
    public List<UUID> findFollowing(UUID userId, int limit) {
        return following.getOrDefault(userId, List.of()).stream().limit(limit).toList();
    }

    @Override
    public boolean canSeeActivityOf(UUID viewerId, UUID ownerId) {
        return viewerId.equals(ownerId) || !privateAccounts.contains(ownerId) || findFollowing(viewerId, Integer.MAX_VALUE).contains(ownerId);
    }

    @Override
    public Set<UUID> findHiddenFrom(UUID viewerId, Collection<UUID> ownerIds) {
        return ownerIds.stream().filter(owner -> !canSeeActivityOf(viewerId, owner)).collect(Collectors.toSet());
    }
}
