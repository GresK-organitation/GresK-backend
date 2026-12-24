package com.gresk.modules.contract.api;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * El caché que se ha pactado en un contrato de actuación.
 *
 * @param showId          {@code null} si solo está vinculado al evento
 * @param eventId         {@code null} si no está vinculado a ninguno
 * @param status          el nombre de su estado, por ejemplo {@code SIGNED}
 * @param signed          también si ya está archivado
 * @param artistName      {@code null} si no se ha indicado
 * @param withholdingType el nombre del tipo de retención, por ejemplo {@code IRPF_DOMESTIC}
 * @param withholdingRate en %; {@code null} si no se ha indicado
 * @param hasSignedPdf    si se ha subido el PDF firmado
 */
public record PerformanceFeeView(UUID contractId, UUID showId, UUID eventId, String referenceNumber, String status, boolean signed,
                                 String artistName, BigDecimal fee, String withholdingType, BigDecimal withholdingRate, boolean hasSignedPdf) {}
