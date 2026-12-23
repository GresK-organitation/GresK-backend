package com.gresk.modules.discovery.application.usecase.demand;

import com.gresk.modules.discovery.application.dto.MyDemand;
import com.gresk.modules.discovery.application.port.in.demand.GetMyDemandUseCase;
import com.gresk.modules.discovery.domain.model.demand.CityDemandTally;
import com.gresk.modules.discovery.domain.model.demand.DemandCity;
import com.gresk.modules.discovery.domain.port.out.DemandHeatmapPort;
import com.gresk.modules.discovery.domain.port.out.DemandSignalRepository;
import com.gresk.modules.user.api.UserApi;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.CitySlug;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetMyDemandService implements GetMyDemandUseCase {

    private static final int MAX_RANKED_CITIES = 1000;

    private final DemandSignalRepository signals;
    private final DemandHeatmapPort heatmap;
    private final FanCityResolver fanCities;
    private final UserApi users;

    @Override
    public MyDemand execute(ArtistId artistId, UserId userId) {
        boolean demandedByMe = signals.existsActive(artistId, userId);
        return users.find(userId.value()).flatMap(fanCities::resolve).map(DemandCity::slug)
                .map(city -> new MyDemand(demandedByMe, city.value(), signals.countActiveInCity(artistId, city), rankOf(artistId, city)))
                .orElseGet(() -> new MyDemand(demandedByMe, null, null, null));
    }

    private Integer rankOf(ArtistId artistId, CitySlug city) {
        List<String> ranking = heatmap.countByCity(artistId, Instant.now(), 1, MAX_RANKED_CITIES).stream()
                .map(CityDemandTally::citySlug).toList();
        int position = ranking.indexOf(city.value());
        return position < 0 ? null : position + 1;
    }
}
