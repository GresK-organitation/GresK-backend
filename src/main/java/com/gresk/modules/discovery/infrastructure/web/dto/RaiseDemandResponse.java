package com.gresk.modules.discovery.infrastructure.web.dto;

public record RaiseDemandResponse(boolean active, long totalActive, long myCityActiveCount, String cityDisplayName) {
}
