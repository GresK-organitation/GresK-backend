package com.gresk.modules.contract.application.command;

import com.gresk.modules.contract.domain.model.valueobject.ContractClause;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.model.valueobject.FinancialTerms;
import com.gresk.modules.contract.domain.model.valueobject.PerformanceDetails;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * El contenido de un borrador. Se sustituye entero: lo que no viene se borra, salvo lo que aquí se dice que se conserva.
 *
 * @param partyA  {@code null} para conservarla; sin datos, se borra
 * @param partyB  {@code null} para conservarla; sin datos, se borra
 * @param clauses {@code null} para conservarlas
 * @param eventId {@code null} para conservar el vínculo
 * @param layout  {@code null} para conservarlo
 */
public record UpdateContractCommand(UUID contractId, UUID promoterId, ContractParty partyA, ContractParty partyB,
                                    PerformanceDetails performance, FinancialTerms financial, List<ContractClause> clauses,
                                    String jurisdiction, String city, LocalDate date, UUID eventId, UUID artistId, UUID riderId,
                                    ContractLayout layout) {}
