package com.gresk.modules.overview.domain.model;

import com.gresk.modules.contract.api.ContractSummaryView;
import com.gresk.modules.email.api.EmailSummaryView;

import java.util.List;

/** Lo que falta por asignar a una producción o marcar como general. Las listas pueden estar recortadas; los totales no. */
public record UnassignedQueue(List<EmailSummaryView> emails, List<ContractSummaryView> contracts, int emailCount, int contractCount) {}
