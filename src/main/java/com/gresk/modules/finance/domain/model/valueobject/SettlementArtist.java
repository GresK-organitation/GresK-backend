package com.gresk.modules.finance.domain.model.valueobject;

/** El artista, tal como estaba en el contrato. Todo menos {@code taxResident} puede faltar. */
public record SettlementArtist(String name, String taxId, String country, boolean taxResident) {}
