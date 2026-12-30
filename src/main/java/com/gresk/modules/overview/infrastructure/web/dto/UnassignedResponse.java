package com.gresk.modules.overview.infrastructure.web.dto;

import java.util.List;

/**
 * @param emailCount    todos los que hay, aunque la lista esté recortada
 * @param contractCount igual que {@code emailCount}
 */
public record UnassignedResponse(List<EmailSummaryResponse> emails, List<ContractSummaryResponse> contracts, int emailCount, int contractCount) {}
