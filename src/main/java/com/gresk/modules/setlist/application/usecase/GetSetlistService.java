package com.gresk.modules.setlist.application.usecase;

import com.gresk.modules.setlist.application.port.in.GetSetlistUseCase;
import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.port.out.SetlistRepository;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetSetlistService implements GetSetlistUseCase {

    private final SetlistRepository setlists;

    @Override
    public Optional<Setlist> execute(UUID eventId) {
        return setlists.findByEvent(new EventId(eventId));
    }
}
