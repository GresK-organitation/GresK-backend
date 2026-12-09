package com.gresk.modules.discovery.application.dto;

public record RaiseDemandSignalResult(boolean active, long totalActiveCount, long myCityActiveCount,
                                       String cityDisplayName) {
}
