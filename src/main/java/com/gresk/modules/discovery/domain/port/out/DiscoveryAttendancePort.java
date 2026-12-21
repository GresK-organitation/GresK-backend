package com.gresk.modules.discovery.domain.port.out;

import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;

import java.time.Instant;
import java.util.List;

/** Asistencia verificada (sellos de pasaporte activos) de un usuario, por artista del cartel. */
public interface DiscoveryAttendancePort {

    List<Attendance> findVerifiedAttendances(UserId userId);

    record Attendance(ArtistId artistId, Instant eventDate) {}
}
