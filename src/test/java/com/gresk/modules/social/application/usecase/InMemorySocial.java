package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.domain.model.FollowRequest;
import com.gresk.modules.social.domain.model.FollowRequestId;
import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.social.domain.port.out.UserPrivacyRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** El grafo de fans, sus solicitudes y su privacidad, en memoria. */
class InMemorySocial implements UserFollowRepository, FollowRequestRepository, UserPrivacyRepository {

    private record Follow(UserId follower, UserId followee) {}

    /** Los más recientes al principio. */
    private final List<Follow> follows = new ArrayList<>();
    private final Map<FollowRequestId, FollowRequest> requests = new LinkedHashMap<>();
    private final Set<UserId> privateAccounts = new HashSet<>();

    @Override
    public boolean follow(UserId followerId, UserId followeeId) {
        if (isFollowing(followerId, followeeId)) return false;
        follows.add(0, new Follow(followerId, followeeId));
        return true;
    }

    @Override
    public boolean unfollow(UserId followerId, UserId followeeId) {
        return follows.remove(new Follow(followerId, followeeId));
    }

    @Override
    public boolean isFollowing(UserId followerId, UserId followeeId) {
        return follows.contains(new Follow(followerId, followeeId));
    }

    @Override
    public Set<UserId> findFollowedAmong(UserId followerId, Collection<UserId> userIds) {
        return userIds.stream().filter(id -> isFollowing(followerId, id)).collect(Collectors.toSet());
    }

    @Override
    public long countFollowers(UserId userId) {
        return followers(userId).size();
    }

    @Override
    public long countFollowing(UserId userId) {
        return followed(userId).size();
    }

    @Override
    public PageResult<UserId> findFollowers(UserId userId, PageQuery page) {
        return page(followers(userId), page);
    }

    @Override
    public PageResult<UserId> findFollowing(UserId userId, PageQuery page) {
        return page(followed(userId), page);
    }

    @Override
    public FollowRequest save(FollowRequest request) {
        requests.put(request.getId(), request);
        return request;
    }

    @Override
    public Optional<FollowRequest> find(UserId requesterId, UserId targetId) {
        return requests.values().stream()
                .filter(request -> request.getRequesterId().equals(requesterId) && request.getTargetId().equals(targetId)).findFirst();
    }

    @Override
    public PageResult<FollowRequest> findPendingFor(UserId targetId, PageQuery page) {
        return page(requests.values().stream().filter(request -> request.isPending() && request.getTargetId().equals(targetId)).toList(), page);
    }

    @Override
    public Set<UserId> findPendingTargets(UserId requesterId, Collection<UserId> targetIds) {
        return targetIds.stream().filter(target -> find(requesterId, target).filter(FollowRequest::isPending).isPresent())
                .collect(Collectors.toSet());
    }

    @Override
    public void deletePending(UserId requesterId, UserId targetId) {
        find(requesterId, targetId).filter(FollowRequest::isPending).ifPresent(request -> requests.remove(request.getId()));
    }

    @Override
    public boolean isPrivate(UserId userId) {
        return privateAccounts.contains(userId);
    }

    @Override
    public Set<UserId> findPrivateAmong(Collection<UserId> userIds) {
        return userIds.stream().filter(this::isPrivate).collect(Collectors.toSet());
    }

    @Override
    public void setPrivate(UserId userId, boolean isPrivate) {
        if (isPrivate) privateAccounts.add(userId);
        else privateAccounts.remove(userId);
    }

    private List<UserId> followers(UserId userId) {
        return follows.stream().filter(follow -> follow.followee().equals(userId)).map(Follow::follower).toList();
    }

    private List<UserId> followed(UserId userId) {
        return follows.stream().filter(follow -> follow.follower().equals(userId)).map(Follow::followee).toList();
    }

    private static <T> PageResult<T> page(List<T> all, PageQuery page) {
        return new PageResult<>(all.stream().skip(page.offset()).limit(page.size()).toList(), page, all.size());
    }
}
