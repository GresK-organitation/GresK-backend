package com.gresk.modules.artist.application.usecase;

import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.domain.model.roster.RosterMemberId;
import com.gresk.modules.artist.domain.port.out.roster.RosterMemberRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRosterMembers implements RosterMemberRepository {

    private final Map<RosterMemberId, RosterMember> stored = new LinkedHashMap<>();

    @Override
    public RosterMember save(RosterMember member) {
        stored.put(member.getId(), member);
        return member;
    }

    @Override
    public Optional<RosterMember> findById(RosterMemberId id) {
        return Optional.ofNullable(stored.get(id));
    }

    @Override
    public List<RosterMember> findByArtistId(ArtistId artistId) {
        return stored.values().stream().filter(member -> member.getArtistId().equals(artistId)).toList();
    }

    @Override
    public boolean existsByArtistIdAndPromoterId(ArtistId artistId, PromoterId promoterId) {
        return findByArtistId(artistId).stream().anyMatch(member -> member.getPromoterId().equals(promoterId));
    }
}
