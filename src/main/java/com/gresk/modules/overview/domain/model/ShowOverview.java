package com.gresk.modules.overview.domain.model;

import com.gresk.modules.agenda.api.TaskView;
import com.gresk.modules.contract.api.ContractSummaryView;
import com.gresk.modules.email.api.EmailSummaryView;
import com.gresk.modules.finance.api.InstallmentView;
import com.gresk.modules.overview.domain.service.ShowReadiness;
import com.gresk.modules.rider.api.ChecklistProgressView;
import com.gresk.modules.show.api.ShowSummaryView;

import java.util.List;

/**
 * Todo lo que cuelga de una producción.
 *
 * @param rider   {@code null} si su ficha de venta no tiene rider o no tiene ficha
 * @param artists sus nombres, en el orden del cartel
 */
public record ShowOverview(ShowSummaryView show, List<ContractSummaryView> contracts, List<EmailSummaryView> emails,
                           List<InstallmentView> installments, ChecklistProgressView rider, List<TaskView> tasks, List<String> artists,
                           ShowReadiness.Result readiness) {}
