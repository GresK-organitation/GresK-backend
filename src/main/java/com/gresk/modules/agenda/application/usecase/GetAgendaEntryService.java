package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.port.in.GetAgendaEntryUseCase;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetAgendaEntryService implements GetAgendaEntryUseCase {

    private final OwnedAgendaEntries ownedEntries;

    @Override
    public AgendaEntry execute(UUID entryId, UUID promoterId) {
        return ownedEntries.find(entryId, promoterId);
    }
}
