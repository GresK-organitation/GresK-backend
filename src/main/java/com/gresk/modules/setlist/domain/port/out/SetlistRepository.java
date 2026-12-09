package com.gresk.modules.setlist.domain.port.out;

import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.model.SetlistId;

import java.util.Optional;

public interface SetlistRepository {
    Setlist save(Setlist setlist);
    Optional<Setlist> findById(SetlistId id);
    Optional<Setlist> findByEventId(EventId eventId);
}
