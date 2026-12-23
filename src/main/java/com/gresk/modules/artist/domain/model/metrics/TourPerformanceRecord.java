package com.gresk.modules.artist.domain.model.metrics;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Cómo fue un concierto pasado de un artista. No se guarda: se calcula al consultarlo.
 *
 * @param grossRevenue    {@code null}, igual que su moneda, si el evento no tiene precio
 * @param feePaid         caché del contrato; {@code null} si no hay contrato
 * @param estimatedMargin entradas menos caché; {@code null} si falta alguno o están en monedas distintas. No es el beneficio: no
 *                        cuenta los gastos de producción
 * @param contractStatus  estado del contrato o {@code NO_CONTRACT}
 */
public record TourPerformanceRecord(UUID eventId, String eventTitle, LocalDate eventDate, String city, String venue,
                                    Integer capacity, Integer ticketsSold, BigDecimal grossRevenue, String revenueCurrency,
                                    BigDecimal feePaid, String feeCurrency, BigDecimal estimatedMargin, String contractStatus) {}
