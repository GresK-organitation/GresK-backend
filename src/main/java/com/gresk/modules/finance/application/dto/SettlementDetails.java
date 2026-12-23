package com.gresk.modules.finance.application.dto;

import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreement;

/** Una liquidación con el acuerdo del que sale. */
public record SettlementDetails(Settlement settlement, SettlementAgreement agreement) {}
