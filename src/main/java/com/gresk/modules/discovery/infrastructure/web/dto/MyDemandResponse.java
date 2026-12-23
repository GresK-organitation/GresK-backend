package com.gresk.modules.discovery.infrastructure.web.dto;

public record MyDemandResponse(boolean demandedByMe, String myCitySlug, Long myCityActiveCount, Integer myCityRank) {
}
