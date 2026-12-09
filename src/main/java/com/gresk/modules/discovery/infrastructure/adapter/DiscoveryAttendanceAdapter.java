package com.gresk.modules.discovery.infrastructure.adapter;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.port.out.DiscoveryAttendancePort;
import com.gresk.modules.discovery.infrastructure.persistence.DiscoveryAttendanceQueryRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DiscoveryAttendanceAdapter implements DiscoveryAttendancePort {

    private final DiscoveryAttendanceQueryRepository queryRepository;

    @Override
    public List<Attendance> findVerifiedAttendances(UserId userId) {
        return queryRepository.findAttendances(userId.value()).stream()
                .map(r -> new Attendance(ArtistId.of(r.getArtistId()), r.getEventDate()))
                .toList();
    }
}
