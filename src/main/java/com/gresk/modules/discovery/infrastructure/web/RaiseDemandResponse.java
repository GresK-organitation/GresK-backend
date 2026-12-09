package com.gresk.modules.discovery.infrastructure.web;

public record RaiseDemandResponse(boolean active, long totalActive, long myCityActiveCount, String cityDisplayName) {
}
