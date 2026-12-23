package com.gresk.modules.contract.api;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * El contrato de un evento.
 *
 * @param status      estado del contrato, tal como lo publica la API de contratos
 * @param fee         caché pactado; {@code null} si no se ha indicado
 * @param feeCurrency {@code null} si no se ha indicado
 */
public record EventContractView(UUID contractId, String status, BigDecimal fee, String feeCurrency) {}
