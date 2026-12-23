package com.gresk.modules.discovery.application.usecase.collection;

import com.gresk.modules.discovery.application.port.in.collection.ListMyDiscoveriesUseCase;
import com.gresk.modules.discovery.application.dto.UserDiscoveryView;
import com.gresk.modules.discovery.domain.model.collection.EarlyStamp;
import com.gresk.modules.discovery.domain.model.collection.UserArtistDiscovery;
import com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfile;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.modules.discovery.domain.port.out.ArtistCatalogPort;
import com.gresk.modules.discovery.domain.port.out.ArtistDiscoveryProfileRepository;
import com.gresk.modules.discovery.domain.port.out.DiscoveryAttendancePort.Attendance;
import com.gresk.modules.discovery.domain.port.out.DiscoveryAttendancePort;
import com.gresk.modules.discovery.domain.port.out.UserArtistDiscoveryRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListMyDiscoveriesService implements ListMyDiscoveriesUseCase {

    private final UserArtistDiscoveryRepository discoveryRepository;
    private final ArtistDiscoveryProfileRepository profileRepository;
    private final ArtistCatalogPort artistCatalogPort;
    private final DiscoveryAttendancePort attendancePort;

    @Transactional(readOnly = true)
    @Override
    public List<UserDiscoveryView> execute(UserId userId) {
        List<Attendance> attendances = attendancePort.findVerifiedAttendances(userId);
        return discoveryRepository.findAllByUser(userId).stream()
                .map(discovery -> toView(discovery, attendances))
                .toList();
    }

    private UserDiscoveryView toView(UserArtistDiscovery discovery, List<Attendance> attendances) {
        ArtistId artistId = discovery.getArtistId();
        SizeTier now = profileRepository.findByArtistId(artistId)
                .map(ArtistDiscoveryProfile::getSizeTier)
                .orElse(discovery.getSizeTierAtDiscovery());
        String name = artistCatalogPort.findById(artistId).map(info -> info.name()).orElse(null);

        boolean attended = attendances.stream().anyMatch(a ->
                a.artistId().equals(artistId) && a.eventDate() != null
                        && a.eventDate().isAfter(discovery.getDiscoveredAt()));
        EarlyStamp stamp = attended ? EarlyStamp.ATTENDED
                : discovery.hasGrown(now) ? EarlyStamp.GREW
                : EarlyStamp.NONE;

        return new UserDiscoveryView(artistId.toString(), name,
                discovery.getSizeTierAtDiscovery(), now,
                discovery.getSizeTierAtDiscovery().depthLevel(),
                discovery.getDiscoveredAt(), discovery.getSources(), stamp);
    }
}
