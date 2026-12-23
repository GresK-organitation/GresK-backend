package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.port.out.DiscoveryAttendancePort;
import com.gresk.modules.discovery.infrastructure.persistence.repository.DiscoveryAttendanceQueryRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DiscoveryAttendancePersistenceAdapter implements DiscoveryAttendancePort {

    private final DiscoveryAttendanceQueryRepository queryRepository;

    @Override
    public List<Attendance> findVerifiedAttendances(UserId userId) {
        return queryRepository.findAttendances(userId.value()).stream()
                .map(r -> new Attendance(ArtistId.of(r.getArtistId()), r.getEventDate()))
                .toList();
    }
}
