package com.gresk.modules.discovery.application.usecase.collection;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.discovery.application.dto.UserDiscoveryView;
import com.gresk.modules.discovery.domain.model.collection.UserArtistDiscovery;
import com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfile;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.modules.discovery.domain.port.out.ArtistDiscoveryProfileRepository;
import com.gresk.modules.discovery.domain.port.out.DiscoveryAttendancePort;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/** Completa los descubrimientos de una persona con lo que ha pasado desde entonces. */
@Component
@RequiredArgsConstructor
class UserDiscoveryViews {

    private final ArtistApi artists;
    private final ArtistDiscoveryProfileRepository profiles;
    private final DiscoveryAttendancePort attendance;

    /** En el mismo orden. Todos tienen que ser de esa persona. */
    List<UserDiscoveryView> of(UserId userId, List<UserArtistDiscovery> discoveries) {
        List<ArtistId> ids = discoveries.stream().map(UserArtistDiscovery::getArtistId).toList();
        Map<UUID, String> names = artists.findAll(ids.stream().map(ArtistId::value).toList()).stream()
                .collect(Collectors.toMap(ArtistView::id, ArtistView::name));
        Map<ArtistId, SizeTier> tiers = profiles.findAllByArtistIds(ids).stream()
                .collect(Collectors.toMap(ArtistDiscoveryProfile::artistId, ArtistDiscoveryProfile::sizeTier));
        Map<ArtistId, Instant> attended = attendance.findLastAttendance(userId, ids);
        return discoveries.stream().map(discovery -> {
            ArtistId artistId = discovery.getArtistId();
            SizeTier now = tiers.getOrDefault(artistId, discovery.getSizeTierAtDiscovery());
            return new UserDiscoveryView(discovery, names.get(artistId.value()), now, discovery.stamp(now, attended.get(artistId)));
        }).toList();
    }
}
