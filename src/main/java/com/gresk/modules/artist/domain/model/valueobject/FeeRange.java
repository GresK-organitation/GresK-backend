package com.gresk.modules.artist.domain.model.valueobject;

import java.math.BigDecimal;

/** Lectura numérica (en euros) del caché de un artista; min == max si es una cifra única. */
public record FeeRange(BigDecimal min, BigDecimal max) {}
