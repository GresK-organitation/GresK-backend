package com.gresk.modules.artist.application.usecase;

import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.modules.artist.domain.port.out.roster.BandMemberRepository;
import com.gresk.shared.domain.id.ArtistId;

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryBandMembers implements BandMemberRepository {

    private final Map<BandMemberId, BandMember> stored = new LinkedHashMap<>();

    @Override
    public BandMember save(BandMember member) {
        stored.put(member.getId(), member);
        return member;
    }

    @Override
    public Optional<BandMember> findById(BandMemberId id) {
        return Optional.ofNullable(stored.get(id));
    }

    @Override
    public List<BandMember> findAllById(Collection<BandMemberId> ids) {
        return stored.values().stream().filter(member -> ids.contains(member.getId())).toList();
    }

    @Override
    public List<BandMember> findByArtistId(ArtistId artistId) {
        return stored.values().stream().filter(member -> member.getArtistId().equals(artistId)).toList();
    }

    @Override
    public List<BandMemberId> findIdsWithDocumentsExpiringBy(LocalDate day) {
        return stored.values().stream().filter(member -> member.isActive() && !member.documentsExpiringBy(day).isEmpty())
                .map(BandMember::getId).toList();
    }
}
