package com.gresk.modules.contract.domain.model.valueobject;

import java.util.UUID;

/**
 * La otra parte de un contrato anterior, para no volver a escribir sus datos.
 *
 * @param artistId el artista de aquel contrato, o {@code null}
 */
public record Counterparty(UUID artistId, ContractParty party) {}
