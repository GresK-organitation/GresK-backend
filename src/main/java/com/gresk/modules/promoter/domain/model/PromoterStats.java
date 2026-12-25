package com.gresk.modules.promoter.domain.model;

import java.math.BigDecimal;

/**
 * Cifras de todos los conciertos de una promotora. Salvo {@code activeEvents} y {@code pendingEvents}, cuentan los
 * publicados y los terminados.
 *
 * @param totalRevenue   lo pagado por las entradas vendidas
 * @param averageRating  media de todas las reseñas; 0 si no hay
 * @param totalAttendees entradas vendidas
 * @param sellThrough    porcentaje del aforo vendido
 * @param activeEvents   publicados que aún no se han celebrado
 * @param pendingEvents  borradores
 */
public record PromoterStats(BigDecimal totalRevenue, long totalEvents, double averageRating, long totalAttendees, double sellThrough,
                            long activeEvents, long pendingEvents, BigDecimal avgTicketPrice) {}
