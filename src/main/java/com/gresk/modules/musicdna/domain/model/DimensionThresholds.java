package com.gresk.modules.musicdna.domain.model;

import java.math.BigDecimal;
import java.util.NavigableMap;
import java.util.TreeMap;

/** Qué etiqueta corresponde a cada ratio: la del mayor límite que alcanza. */
public record DimensionThresholds(NavigableMap<BigDecimal, String> labelsByLowerBound) {

    public DimensionThresholds {
        if (labelsByLowerBound.isEmpty()) throw new IllegalArgumentException("Hace falta al menos un límite");
    }

    /** @param boundsAndLabels límite inferior y etiqueta, alternados */
    static DimensionThresholds of(String... boundsAndLabels) {
        if (boundsAndLabels.length % 2 != 0) throw new IllegalArgumentException("Cada límite necesita su etiqueta");
        NavigableMap<BigDecimal, String> labels = new TreeMap<>();
        for (int i = 0; i < boundsAndLabels.length; i += 2) labels.put(new BigDecimal(boundsAndLabels[i]), boundsAndLabels[i + 1]);
        return new DimensionThresholds(labels);
    }

    public String labelFor(BigDecimal ratio) {
        var entry = labelsByLowerBound.floorEntry(ratio);
        return (entry != null ? entry : labelsByLowerBound.firstEntry()).getValue();
    }
}
