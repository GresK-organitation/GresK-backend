package com.gresk.modules.promoter.infrastructure.web.dto;

import com.gresk.modules.promoter.application.dto.PromoterDashboard;
import com.gresk.modules.promoter.application.dto.PromoterProfile;
import com.gresk.modules.promoter.domain.model.PromoterStats;
import com.gresk.shared.domain.MusicGenre;

import java.math.BigDecimal;
import java.util.Set;

public record PromoterDashboardResponse(
        String name, String logoUrl, String description, String street, String city, String country, Set<MusicGenre> musicalGenres,
        BigDecimal totalRevenue, long totalEvents, double averageRating, long totalAttendees, double sellThrough, long activeEvents,
        long pendingEvents, BigDecimal avgTicketPrice, long bringThemLeadsInMyCity, long bringThemNewVotesLast7Days) {

    public static PromoterDashboardResponse from(PromoterDashboard dashboard) {
        PromoterProfile profile = dashboard.profile();
        PromoterStats stats = dashboard.stats();
        return new PromoterDashboardResponse(profile.name(), profile.logoUrl(), profile.description(), profile.street(),
                profile.city(), profile.country(), profile.musicalGenres(), stats.totalRevenue(), stats.totalEvents(),
                stats.averageRating(), stats.totalAttendees(), stats.sellThrough(), stats.activeEvents(), stats.pendingEvents(),
                stats.avgTicketPrice(), dashboard.leadsInMyCity(), dashboard.newVotesLast7Days());
    }
}
