package com.gresk.modules.rider.infrastructure.web.dto;

import java.math.BigDecimal;

public record StageDimensionsResponse(BigDecimal widthMeters, BigDecimal depthMeters, BigDecimal minHeightMeters, Integer powerOutlets,
                                      boolean hasDrumRiser) {}
