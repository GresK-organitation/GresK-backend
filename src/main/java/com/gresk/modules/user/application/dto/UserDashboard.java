package com.gresk.modules.user.application.dto;

import com.gresk.modules.user.domain.model.EventRecommendation;
import com.gresk.modules.user.domain.model.MusicRecommendation;
import com.gresk.modules.user.domain.model.UserTier;
import com.gresk.shared.domain.MusicGenre;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/** El inicio de un fan: su perfil y lo que se le recomienda. */
public record UserDashboard(UUID userId, String name, String description, String city, UserTier tier, int points, String avatarUrl,
                            Set<MusicGenre> genres, List<EventRecommendation> events, List<MusicRecommendation> music) {}
