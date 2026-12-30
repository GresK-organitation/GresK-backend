package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.port.in.CompleteTaskUseCase;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.port.out.AgendaEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CompleteTaskService implements CompleteTaskUseCase {

    private final OwnedAgendaEntries ownedEntries;
    private final AgendaEntryRepository entries;

    @Override
    public AgendaEntry execute(UUID entryId, UUID promoterId) {
        AgendaEntry entry = ownedEntries.find(entryId, promoterId);
        entry.complete();
        return entries.save(entry);
    }
}
