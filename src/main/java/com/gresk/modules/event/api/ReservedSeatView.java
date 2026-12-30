package com.gresk.modules.event.api;

import java.math.BigDecimal;

/** Plaza ocupada, con el precio al que se vende en ese momento. */
public record ReservedSeatView(BigDecimal price, String currency) {}
