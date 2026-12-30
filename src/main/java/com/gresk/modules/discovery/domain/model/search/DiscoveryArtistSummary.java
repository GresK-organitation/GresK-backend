package com.gresk.modules.discovery.domain.model.search;

import com.gresk.modules.discovery.domain.model.profile.NextConcert;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.shared.domain.id.ArtistId;

import java.math.BigDecimal;
import java.util.List;

/**
 * Un artista en la lista de Explora.
 *
 * @param nextConcert {@code null} si no tiene ninguno
 * @param city        la que ha elegido su promotora o, si no, la de origen
 */
public record DiscoveryArtistSummary(ArtistId artistId, String name, String origin, List<String> genres, String imageAssetId,
                                     SizeTier sizeTier, Integer spotifyPopularity, BigDecimal greskScore, double avgRating,
                                     int reviews, int demand, NextConcert nextConcert, String city,
                                     List<String> styleTags, List<String> soundsLike, String spotifyUrl, String spotifyImageUrl) {}
