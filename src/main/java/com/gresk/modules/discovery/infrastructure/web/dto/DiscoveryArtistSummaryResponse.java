package com.gresk.modules.discovery.infrastructure.web.dto;

import com.gresk.modules.discovery.domain.model.profile.SizeTier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record DiscoveryArtistSummaryResponse(UUID artistId, String name, String origin, List<String> genres, String imageAssetId,
                                             SizeTier sizeTier, Integer spotifyPopularity, BigDecimal greskScore, double avgRating,
                                             int greskReviewCount, int greskDemandCount, boolean hasUpcomingEvents,
                                             LocalDate nextEventDate, String nextEventCity, String city, List<String> styleTags,
                                             List<String> soundsLike, String spotifyUrl, String spotifyImageUrl) {}
