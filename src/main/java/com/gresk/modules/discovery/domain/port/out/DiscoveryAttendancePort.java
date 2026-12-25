package com.gresk.modules.discovery.domain.port.out;

import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;

/** A qué artistas ha visto en directo una persona, según los sellos de su pasaporte. */
public interface DiscoveryAttendancePort {

    /** De esos artistas, los que ha visto y la fecha del último concierto. */
    Map<ArtistId, Instant> findLastAttendance(UserId userId, Collection<ArtistId> artistIds);
}
