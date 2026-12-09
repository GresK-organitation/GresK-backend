package com.gresk.modules.discovery.infrastructure.web;

public record MyDemandResponse(boolean demandedByMe, String myCitySlug, Long myCityActiveCount, Integer myCityRank) {
}
