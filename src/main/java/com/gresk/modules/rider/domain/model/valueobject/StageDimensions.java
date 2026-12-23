package com.gresk.modules.rider.domain.model.valueobject;

import java.math.BigDecimal;

/** Medidas mínimas del escenario. Las que falten son {@code null}. */
public record StageDimensions(BigDecimal widthMeters, BigDecimal depthMeters, BigDecimal minHeightMeters, Integer powerOutlets,
                              boolean hasDrumRiser) {

    public static final StageDimensions UNSPECIFIED = new StageDimensions(null, null, null, null, false);

    public boolean hasFloorArea() {
        return widthMeters != null && depthMeters != null;
    }
}
