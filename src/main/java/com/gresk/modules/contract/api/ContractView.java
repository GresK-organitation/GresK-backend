package com.gresk.modules.contract.api;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Lo que hace falta de un contrato para pagarlo y liquidarlo.
 *
 * @param eventId  {@code null} si no está vinculado a ninguno
 * @param fee      caché pactado; {@code null} si no se ha indicado
 * @param currency {@code null} si no se ha indicado
 */
public record ContractView(UUID id, boolean signed, UUID eventId, BigDecimal fee, String currency, Artist artist) {

    /** La otra parte del contrato. Todo menos {@code taxResident} puede faltar. */
    public record Artist(String name, String taxId, String country, boolean taxResident) {}
}
