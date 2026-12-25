package com.gresk.modules.user.application.usecase;

import com.gresk.modules.user.application.dto.UserDashboard;
import com.gresk.modules.user.application.port.in.GetUserDashboardUseCase;
import com.gresk.modules.user.domain.exception.UserNotFoundException;
import com.gresk.modules.user.domain.model.MusicRecommendation;
import com.gresk.modules.user.domain.model.User;
import com.gresk.modules.user.domain.port.out.EventRecommendationPort;
import com.gresk.modules.user.domain.port.out.UserRepository;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.valueobject.AssetId;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/** Sin transacción: pregunta a Spotify, y no debe retener una conexión mientras contesta. */
@Service
@RequiredArgsConstructor
public class GetUserDashboardService implements GetUserDashboardUseCase {

    private final UserRepository users;
    private final EventRecommendationPort events;
    private final MusicRecommender music;
    private final ImageUrlResolverPort images;

    @Override
    @Timed("gresk.usecase")
    public UserDashboard execute(UUID userId) {
        UserId id = UserId.of(userId);
        User user = users.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        String defaultImage = images.resolveOrDefault(AssetId.of(null));
        List<MusicRecommendation> tracks = music.recommend(userId, user.getMusicGenres(), user.getCity().value()).stream()
                .map(track -> track.withDefaultImage(defaultImage)).toList();

        return new UserDashboard(userId, user.getName().value(), user.getDescription().value(), user.getCity().value(),
                user.getTier(), user.getLoyaltyPoints(),
                images.resolveOrDefault(user.getAvatarAssetId()), user.getMusicGenres(),
                events.findTopEvents(user.getCity(), user.getMusicGenres()), tracks);
    }
}
