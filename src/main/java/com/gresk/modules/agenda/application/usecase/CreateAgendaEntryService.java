package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.command.CreateAgendaEntryCommand;
import com.gresk.modules.agenda.application.port.in.CreateAgendaEntryUseCase;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.port.out.AgendaEntryRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateAgendaEntryService implements CreateAgendaEntryUseCase {

    private final AgendaEntryRepository entries;

    @Override
    public AgendaEntry execute(CreateAgendaEntryCommand command) {
        return entries.save(AgendaEntry.create(PromoterId.of(command.promoterId()), command.type(), command.details(), command.recurrence()));
    }
}
