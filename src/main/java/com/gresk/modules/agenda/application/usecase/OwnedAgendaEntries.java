package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.domain.exception.AgendaEntryNotFoundException;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.AgendaEntryId;
import com.gresk.modules.agenda.domain.model.valueobject.AgendaPeriod;
import com.gresk.modules.agenda.domain.port.out.AgendaEntryRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class OwnedAgendaEntries {

    private final AgendaEntryRepository entries;

    /** Si es de otra promotora, como si no existiera. */
    AgendaEntry find(UUID entryId, UUID promoterId) {
        return entries.findByIdAndPromoter(new AgendaEntryId(entryId), PromoterId.of(promoterId))
                .orElseThrow(() -> new AgendaEntryNotFoundException(entryId));
    }

    /** Cambia una repetición de la serie; si ya se había cambiado o borrado, vale solo lo último. */
    AgendaEntry replace(AgendaEntry series, AgendaEntry replacement) {
        AgendaPeriod day = AgendaPeriod.dayOf(replacement.getExceptionDate());
        entries.deleteReplacedOccurrences(series.getId(), day.from(), day.to());
        return entries.save(replacement);
    }
}
