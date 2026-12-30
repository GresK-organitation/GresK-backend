package com.gresk.modules.finance.api;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Un pago ya hecho a un artista.
 *
 * @param date            no puede ser futura
 * @param withholdingRate en %; {@code null} para la que corresponde a {@code withholding}
 */
public record ArtistPayment(LocalDate date, String method, WithholdingKind withholding, BigDecimal withholdingRate) {}
