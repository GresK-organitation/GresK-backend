package com.gresk.modules.quotation.domain.port.out;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Modelo de lectura: dónde se ha usado cada proveedor de una promotora, a partir de las líneas de
 * cotización a las que se le asignó (único vínculo real entre un proveedor y una producción).
 */
public interface SupplierUsageQueryPort {

    /** Una fila por proveedor con al menos una línea asignada en cotizaciones de la promotora. */
    List<SupplierUsageSummary> summarize(UUID promoterId);

    /** Líneas de cotización asignadas al proveedor, de la más reciente a la más antigua. */
    List<SupplierUsageLine> linesOf(UUID promoterId, UUID supplierId);

    record SupplierUsageSummary(UUID supplierId, int eventsCount, BigDecimal totalSpent, String currency,
                                Instant lastUsedAt, String lastEventTitle) {
    }

    record SupplierUsageLine(UUID eventId, String eventTitle, Instant eventDate, String description,
                             int quantity, BigDecimal unitCost, String currency, BigDecimal subtotal) {
    }
}
