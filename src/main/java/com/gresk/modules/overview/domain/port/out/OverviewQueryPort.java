package com.gresk.modules.overview.domain.port.out;

import com.gresk.modules.overview.domain.service.ShowSuggestionScorer;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Consultas de solo lectura que cruzan módulos (producciones, contratos, emails, pagos, riders,
 * agenda). Todas se acotan a la promotora. No contienen reglas de negocio.
 */
public interface OverviewQueryPort {

    Optional<ShowRow> findShow(UUID showId, UUID promoterId);

    List<ContractRow> contractsOfShow(UUID promoterId, UUID showId, UUID eventId);

    List<EmailRow> emailsOfShow(UUID promoterId, UUID showId, UUID eventId);

    List<InstallmentRow> installmentsOfShow(UUID promoterId, UUID showId, UUID eventId);

    Optional<RiderRow> riderOfEvent(UUID eventId);

    List<TaskRow> openTasksOfEvent(UUID promoterId, UUID eventId);

    List<String> artistNamesOfEvent(UUID eventId);

    UnassignedRows unassigned(UUID promoterId, int limit);

    SearchRows search(UUID promoterId, String query, int limitPerGroup);

    Optional<EmailText> emailText(UUID emailId, UUID promoterId);

    List<ShowSuggestionScorer.Candidate> openShowCandidates(UUID promoterId);

    // ── Filas ─────────────────────────────────────────────────────────────────

    record ShowRow(UUID id, String name, String status, Instant scheduledDate, String venueName,
                   Integer confirmedCapacity, UUID venueId, UUID linkedEventId) {}

    record ContractRow(UUID id, String referenceNumber, String type, String status, String partyBName,
                       BigDecimal feeAmount, String feeCurrency) {}

    record EmailRow(UUID id, String subject, String fromName, String fromAddress, String classification,
                    String processingStatus, Instant receivedAt) {}

    record InstallmentRow(UUID id, UUID contractId, String purpose, BigDecimal amount, String currency,
                          LocalDate dueDate, String status) {}

    record RiderRow(int requiredTotal, int requiredUnconfirmed) {}

    record TaskRow(UUID id, String title, Instant startAt) {}

    record UnassignedRows(List<EmailRow> emails, List<ContractRow> contracts, int emailCount, int contractCount) {}

    record SearchHit(String id, String title, String detail) {}

    record SearchRows(List<SearchHit> shows, List<SearchHit> artists, List<SearchHit> contracts, List<SearchHit> emails) {}

    record EmailText(String subject, String bodyText, String fromName, String linkStatus) {}
}
