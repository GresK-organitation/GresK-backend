package com.gresk.modules.logistics.infrastructure.adapter;

import com.gresk.modules.artist.api.ArtistTeamApi;
import com.gresk.modules.artist.api.BandMemberView;
import com.gresk.modules.logistics.domain.port.out.BandMemberLogisticsQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Los músicos y su documentación, leídos del módulo {@code artist}, para el grupo de viaje y el Tour Book. */
@Component
@RequiredArgsConstructor
public class BandMemberLogisticsQueryAdapter implements BandMemberLogisticsQueryPort {

    private final ArtistTeamApi teams;

    @Override
    public Map<UUID, BandMemberLogisticsView> findViews(Set<UUID> bandMemberIds) {
        if (bandMemberIds == null || bandMemberIds.isEmpty()) return Map.of();
        return teams.findBandMembers(bandMemberIds).stream().collect(Collectors.toMap(BandMemberView::id,
                BandMemberLogisticsQueryAdapter::toView));
    }

    private static BandMemberLogisticsView toView(BandMemberView member) {
        return new BandMemberLogisticsView(member.id(), member.name(), member.roleInBand(), member.documents().stream()
                .map(document -> new DocumentView(document.type().name(), document.documentNumber(), document.issuingCountry(),
                        document.expiryDate()))
                .toList());
    }
}
