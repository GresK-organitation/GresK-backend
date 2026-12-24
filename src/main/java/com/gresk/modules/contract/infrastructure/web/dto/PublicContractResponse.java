package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.LogoPosition;
import com.gresk.modules.contract.domain.model.valueobject.LogoSize;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Lo que ve quien abre un enlace compartido: el contenido del contrato, sin identificadores internos ni correos. */
public record PublicContractResponse(
        String referenceNumber,
        ContractType type,
        ContractStatus status,
        PartyResponse partyA,
        PartyResponse partyB,
        PerformanceResponse performanceDetails,
        BigDecimal feeAmount,
        String feeCurrency,
        List<PaymentTermDto> paymentTerms,
        List<ClauseDto> clauses,
        String jurisdiction,
        String contractCity,
        LocalDate contractDate,
        Look look) {

    /** Cómo se ve; el logo va incrustado porque quien abre el enlace no tiene cuenta. */
    public record Look(String title, String intro, String footer, String logoDataUrl, LogoPosition logoPosition, LogoSize logoSize,
                       String accentColor) {}
}
