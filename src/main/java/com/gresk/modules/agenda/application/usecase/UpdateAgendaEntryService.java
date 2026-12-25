package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.command.UpdateAgendaEntryCommand;
import com.gresk.modules.agenda.application.port.in.UpdateAgendaEntryUseCase;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.port.out.AgendaEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateAgendaEntryService implements UpdateAgendaEntryUseCase {

    private final OwnedAgendaEntries ownedEntries;
    private final AgendaEntryRepository entries;

    @Override
    public AgendaEntry execute(UpdateAgendaEntryCommand command) {
        AgendaEntry entry = ownedEntries.find(command.entryId(), command.promoterId());
        return switch (command.scope()) {
            case ALL -> editAll(entry, command.details());
            case THIS_ONLY -> ownedEntries.replace(entry, entry.replaceOccurrence(command.occurrence(), command.details()));
            case THIS_AND_FOLLOWING -> entry.startsAt(command.occurrence())
                    ? editAll(entry, command.details())
                    : split(entry, command.occurrence(), command.details());
        };
    }

    /** Las repeticiones que se habían cambiado o borrado vuelven a ser como las demás. */
    private AgendaEntry editAll(AgendaEntry entry, EntryDetails details) {
        if (entry.isRecurring()) entries.deleteReplacedOccurrences(entry.getId(), Instant.EPOCH);
        entry.edit(details);
        return entries.save(entry);
    }

    private AgendaEntry split(AgendaEntry series, Instant occurrence, EntryDetails details) {
        AgendaEntry rest = series.splitAt(occurrence, details);
        entries.deleteReplacedOccurrences(series.getId(), occurrence);
        entries.save(series);
        return entries.save(rest);
    }
}
