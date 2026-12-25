package com.gresk.modules.contract.application.command;

import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;

import java.util.UUID;

/**
 * @param partyA            los datos de la promotora
 * @param withSystemClauses si empieza con las cláusulas de sistema de su tipo o sin ninguna
 * @param eventId           {@code null} si no se vincula a ninguno
 * @param artistId          {@code null} si no se vincula a ninguno
 */
public record CreateContractCommand(UUID promoterId, ContractType type, ContractParty partyA, boolean withSystemClauses, UUID eventId,
                                    UUID artistId) {}
