package com.gresk.modules.curation.application.usecase;

import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.domain.model.CuratedListId;
import com.gresk.modules.curation.domain.port.out.CuratedListRepository;
import com.gresk.modules.curation.domain.port.out.ListFollowerRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Las listas y quién las sigue, en memoria. */
class InMemoryCuratedLists implements CuratedListRepository, ListFollowerRepository {

    private final Map<CuratedListId, CuratedList> lists = new LinkedHashMap<>();
    private final Map<CuratedListId, Set<UserId>> followers = new HashMap<>();

    @Override
    public CuratedList save(CuratedList list) {
        lists.put(list.getId(), list);
        return list;
    }

    @Override
    public Optional<CuratedList> findById(CuratedListId id) {
        return Optional.ofNullable(lists.get(id));
    }

    @Override
    public PageResult<CuratedList> findByOwner(UserId ownerId, PageQuery page) {
        return page(lists.values().stream().filter(list -> list.belongsTo(ownerId)), page);
    }

    @Override
    public PageResult<CuratedList> findPublic(Set<UserId> hiddenOwners, PageQuery page) {
        return page(lists.values().stream().filter(list -> isShown(list, hiddenOwners)), page);
    }

    @Override
    public Set<UserId> findPublicOwners() {
        return lists.values().stream().filter(CuratedList::isPublic).map(CuratedList::getOwnerId).collect(Collectors.toSet());
    }

    @Override
    public PageResult<CuratedList> findFollowedBy(UserId userId, Set<UserId> hiddenOwners, PageQuery page) {
        return page(followedBy(userId).filter(list -> list.belongsTo(userId) || isShown(list, hiddenOwners)), page);
    }

    @Override
    public Set<UserId> findOwnersFollowedBy(UserId userId) {
        return followedBy(userId).map(CuratedList::getOwnerId).collect(Collectors.toSet());
    }

    @Override
    public void delete(CuratedListId id) {
        lists.remove(id);
        followers.remove(id);
    }

    @Override
    public void follow(CuratedListId listId, UserId userId) {
        followers.computeIfAbsent(listId, id -> new LinkedHashSet<>()).add(userId);
    }

    @Override
    public void unfollow(CuratedListId listId, UserId userId) {
        followers.getOrDefault(listId, new HashSet<>()).remove(userId);
    }

    @Override
    public PageResult<UserId> findFollowers(CuratedListId listId, PageQuery page) {
        return page(followers.getOrDefault(listId, Set.of()).stream(), page);
    }

    private Stream<CuratedList> followedBy(UserId userId) {
        return lists.values().stream().filter(list -> followers.getOrDefault(list.getId(), Set.of()).contains(userId));
    }

    private static boolean isShown(CuratedList list, Set<UserId> hiddenOwners) {
        return list.isPublic() && !hiddenOwners.contains(list.getOwnerId());
    }

    private static <T> PageResult<T> page(Stream<T> found, PageQuery page) {
        List<T> all = found.toList();
        return new PageResult<>(all.stream().skip(page.offset()).limit(page.size()).toList(), page, all.size());
    }
}
