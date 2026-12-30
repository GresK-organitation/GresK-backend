package com.gresk.modules.finance.infrastructure.web.dto;

import com.gresk.modules.finance.domain.model.SettlementStatus;
import com.gresk.modules.finance.domain.model.valueobject.PercentageBase;
import com.gresk.modules.finance.domain.model.valueobject.SettlementDealType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Una liquidación con lo pactado en su acuerdo.
 *
 * @param guaranteedAmount    lo pactado; {@code null} si el acuerdo no garantiza nada
 * @param ticketVatRate       el IVA de la entrada, en %
 * @param vatDeducted         cero si el porcentaje va sobre la taquilla con IVA
 * @param netBoxOffice        sobre lo que va el porcentaje: la bruta menos el IVA y la comisión descontados
 * @param artistPayableAmount antes de retenciones y sin restar los anticipos
 * @param paidAmount          lo ya pagado al artista por ese contrato, antes de retenciones
 * @param overpaidAmount      lo pagado de más, que tiene que devolver; cero si no lo hay
 * @param saleOver            si ya no se venden entradas: hasta entonces solo es una simulación y no se puede aprobar
 * @param agreementActive     si es la que cuenta para ese contrato; falso cuando se corrigió con otra
 * @param approvedAt          {@code null} mientras es un borrador
 */
public record SettlementResponse(UUID id, UUID settlementAgreementId, UUID linkedContractId, UUID linkedEventId, String artistName, SettlementStatus status,
                                 SettlementDealType dealType, String currency, BigDecimal guaranteedAmount, BigDecimal artistPercentage,
                                 BigDecimal revenueThreshold, PercentageBase percentageBase, BigDecimal grossBoxOffice,
                                 BigDecimal ticketVatRate, BigDecimal vatDeducted, BigDecimal netBoxOffice, BigDecimal ticketingCommissionDeducted,
                                 BigDecimal guaranteedComponent, BigDecimal percentageComponent, BigDecimal artistPayableAmount,
                                 BigDecimal paidAmount, BigDecimal overpaidAmount, String eventTitle, Instant eventDate, boolean saleOver,
                                 boolean agreementActive, Instant calculatedAt, Instant approvedAt) {}
