package com.gresk.modules.contract.api.event;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Un contrato acaba de quedar firmado. Se publica una vez por contrato.
 *
 * @param type         tipo de contrato, tal como lo publica la API
 * @param eventId      {@code null} si no está vinculado a ningún evento
 * @param counterparty la otra parte, o {@code null} si no se ha indicado
 * @param fee          caché pactado, o {@code null} si no se ha indicado
 * @param currency     ISO 4217, o {@code null} si no hay condiciones económicas
 */
public record ContractSignedEvent(UUID contractId, UUID promoterId, String type, UUID eventId, String referenceNumber,
                                  String counterparty, BigDecimal fee, String currency) {}
