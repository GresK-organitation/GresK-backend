package com.gresk.modules.expense.domain.port.out;

import com.gresk.modules.expense.domain.model.ContractFee;
import com.gresk.modules.expense.domain.model.ExpenseRecord;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface ExpenseRepositoryPort {

    /** Bloquea la producción hasta el final de la transacción: dos clics en "pagar" no pagan dos veces. */
    void lockProduction(UUID showId, UUID promoterId);

    /** @param showId null = todas las producciones de la promotora. */
    List<Production> productions(UUID promoterId, UUID showId);

    Optional<UUID> showOfEvent(UUID eventId, UUID promoterId);

    List<ExpenseRecord> records(UUID promoterId, UUID showId);

    List<ContractFee> contractFees(UUID promoterId, UUID showId);

    Optional<ExpenseRecord> findRecord(UUID id, UUID promoterId);

    void save(ExpenseRecord expense);

    void delete(UUID id, UUID promoterId);

    /** Último IBAN usado por la promotora para cada beneficiario (clave en minúsculas). */
    Map<String, String> rememberedIbans(UUID promoterId);

    /** Costes del simulador; los de por asistente, ya multiplicados por la asistencia prevista. */
    List<SimulatedCost> simulatedCosts(UUID showId);

    /** Adjunto de un email de esa producción; vacío si no es suyo o está bloqueado. */
    Optional<String> attachmentName(UUID attachmentId, UUID showId, UUID promoterId);

    record Production(UUID id, String name, String status, Instant date, UUID eventId,
                      int ticketsSold, int ticketsUsed, BigDecimal grossBoxOffice, String currency,
                      Closing closing) {}

    /** Cifras con las que se cerró la producción; null si sigue abierta. */
    record Closing(int attendance, BigDecimal revenue, BigDecimal costs, BigDecimal net, Instant closedAt) {}

    record SimulatedCost(String category, String label, BigDecimal amount) {}
}
