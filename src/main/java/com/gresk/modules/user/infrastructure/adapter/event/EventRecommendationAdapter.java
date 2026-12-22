package com.gresk.modules.user.infrastructure.adapter.event;

import com.gresk.modules.event.api.EventCatalogApi;
import com.gresk.modules.event.api.UpcomingEventView;
import com.gresk.modules.user.domain.model.EventRecommendation;
import com.gresk.modules.user.domain.port.out.EventRecommendationPort;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.City;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class EventRecommendationAdapter implements EventRecommendationPort {

    private static final int MAX_RECOMMENDATIONS = 3;

    private final EventCatalogApi events;
    private final ImageUrlResolverPort images;

    @Override
    public List<EventRecommendation> findTopEvents(City city, Set<MusicGenre> genres) {
        List<UpcomingEventView> found = events.findUpcoming(city.value(), genres, MAX_RECOMMENDATIONS);
        if (found.isEmpty()) found = events.findUpcoming(null, genres, MAX_RECOMMENDATIONS);
        return found.stream().map(this::toRecommendation).toList();
    }

    private EventRecommendation toRecommendation(UpcomingEventView event) {
        String location = event.venueName() != null && !event.venueName().isBlank() ? event.venueName() : event.city();
        String genres = event.genres().stream().map(Enum::name).sorted().collect(Collectors.joining(", "));
        return new EventRecommendation(event.id(), event.title(), location, event.date(),
                images.resolveOrDefault(AssetId.of(event.coverAssetId())), genres, event.price());
    }
}
