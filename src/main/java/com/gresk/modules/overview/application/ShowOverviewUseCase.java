package com.gresk.modules.overview.application;

import com.gresk.modules.overview.domain.port.out.OverviewQueryPort;
import com.gresk.modules.overview.domain.port.out.OverviewQueryPort.*;
import com.gresk.modules.overview.domain.service.ShowReadiness;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Expediente de una producción: todo lo que cuelga de ella en una sola llamada, más lo que le falta para avanzar. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShowOverviewUseCase {

    private final OverviewQueryPort query;

    public record Overview(ShowRow show, List<ContractRow> contracts, List<EmailRow> emails,
                           List<InstallmentRow> installments, RiderRow rider, List<TaskRow> tasks,
                           List<String> artists, ShowReadiness.Result readiness) {}

    public static class ShowNotFoundException extends RuntimeException {
        public ShowNotFoundException(UUID id) {
            super("Producción no encontrada: " + id);
        }
    }

    public Overview execute(UUID showId, UUID promoterId) {
        ShowRow show = query.findShow(showId, promoterId).orElseThrow(() -> new ShowNotFoundException(showId));
        UUID eventId = show.linkedEventId();

        List<ContractRow> contracts = query.contractsOfShow(promoterId, showId, eventId);
        List<EmailRow> emails = query.emailsOfShow(promoterId, showId, eventId);
        List<InstallmentRow> installments = query.installmentsOfShow(promoterId, showId, eventId);
        RiderRow rider = query.riderOfEvent(eventId).orElse(null);
        List<TaskRow> tasks = query.openTasksOfEvent(promoterId, eventId);
        List<String> artists = query.artistNamesOfEvent(eventId);

        var facts = new ShowReadiness.Facts(
                show.status(),
                show.scheduledDate() != null,
                show.venueId() != null || show.venueName() != null,
                eventId != null,
                contracts.stream().anyMatch(c -> "SIGNED".equals(c.status())),
                rider != null);

        return new Overview(show, contracts, emails, installments, rider, tasks, artists, ShowReadiness.evaluate(facts));
    }
}
