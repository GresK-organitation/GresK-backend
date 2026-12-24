package com.gresk.modules.overview.application.usecase;

import com.gresk.modules.agenda.api.AgendaApi;
import com.gresk.modules.agenda.api.TaskView;
import com.gresk.modules.contract.api.ContractDirectoryApi;
import com.gresk.modules.contract.api.ContractSummaryView;
import com.gresk.modules.email.api.EmailDirectoryApi;
import com.gresk.modules.finance.api.InstallmentApi;
import com.gresk.modules.overview.application.port.in.GetShowOverviewUseCase;
import com.gresk.modules.overview.domain.model.ShowOverview;
import com.gresk.modules.overview.domain.service.ShowReadiness;
import com.gresk.modules.rider.api.ChecklistProgressView;
import com.gresk.modules.rider.api.RiderApi;
import com.gresk.modules.show.api.ShowDirectoryApi;
import com.gresk.modules.show.api.ShowSummaryView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetShowOverviewService implements GetShowOverviewUseCase {

    private static final int MAX_EMAILS = 50;
    private static final int MAX_TASKS = 50;

    private final ShowDirectoryApi shows;
    private final ContractDirectoryApi contracts;
    private final EmailDirectoryApi emails;
    private final InstallmentApi installments;
    private final RiderApi riders;
    private final AgendaApi agenda;
    private final LineUps lineUps;

    @Override
    public ShowOverview execute(UUID showId, UUID promoterId) {
        ShowSummaryView show = shows.get(showId, promoterId);
        UUID eventId = show.eventId();
        List<ContractSummaryView> showContracts = contracts.findByShow(showId, eventId, promoterId);
        // El rider y las tareas cuelgan de la ficha de venta, no de la producción
        ChecklistProgressView rider = eventId == null ? null : riders.findChecklistProgress(eventId).orElse(null);
        List<TaskView> tasks = eventId == null ? List.of() : agenda.findOpenTasks(eventId, promoterId, MAX_TASKS);
        return new ShowOverview(show, showContracts, emails.findByShow(showId, eventId, promoterId, MAX_EMAILS),
                installments.findByContracts(showContracts.stream().map(ContractSummaryView::id).toList(), promoterId), rider, tasks,
                eventId == null ? List.of() : lineUps.namesByEvent(Stream.of(eventId)).getOrDefault(eventId, List.of()),
                ShowReadiness.evaluate(facts(show, showContracts, rider)));
    }

    private static ShowReadiness.Facts facts(ShowSummaryView show, List<ContractSummaryView> contracts, ChecklistProgressView rider) {
        return new ShowReadiness.Facts(show.status(), show.date() != null, show.venueId() != null || show.venueName() != null,
                show.eventId() != null, contracts.stream().anyMatch(ContractSummaryView::signed), rider != null);
    }
}
