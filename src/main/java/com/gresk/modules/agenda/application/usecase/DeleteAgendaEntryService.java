package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.command.DeleteAgendaEntryCommand;
import com.gresk.modules.agenda.application.port.in.DeleteAgendaEntryUseCase;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.port.out.AgendaEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional
public class DeleteAgendaEntryService implements DeleteAgendaEntryUseCase {

    private final OwnedAgendaEntries ownedEntries;
    private final AgendaEntryRepository entries;

    @Override
    public void execute(DeleteAgendaEntryCommand command) {
        AgendaEntry entry = ownedEntries.find(command.entryId(), command.promoterId());
        switch (command.scope()) {
            case ALL -> entries.delete(entry.getId());
            case THIS_ONLY -> ownedEntries.replace(entry, entry.cancelOccurrence(command.occurrence()));
            case THIS_AND_FOLLOWING -> deleteFrom(entry, command.occurrence());
        }
    }

    private void deleteFrom(AgendaEntry series, Instant occurrence) {
        if (series.startsAt(occurrence)) {
            entries.delete(series.getId());
            return;
        }
        series.endBefore(occurrence);
        entries.deleteReplacedOccurrences(series.getId(), occurrence);
        entries.save(series);
    }
}
