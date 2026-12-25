package com.gresk.modules.discovery.application.usecase.demand;

import com.gresk.modules.discovery.domain.model.demand.DemandCity;
import com.gresk.modules.discovery.domain.port.out.GeoCityRepository;
import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.valueobject.CitySlug;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** La ciudad de un fan, que en su perfil es texto libre, situada en el catálogo si está en él. */
@Component
@RequiredArgsConstructor
class FanCityResolver {

    private final GeoCityRepository cities;

    /** Vacío si no ha escrito ninguna o si no tiene letras ni números. */
    Optional<DemandCity> resolve(UserView fan) {
        return CitySlug.tryFromRaw(fan.city()).map(slug -> cities.findBySlug(slug)
                .map(city -> DemandCity.of(fan.city(), city))
                .orElseGet(() -> DemandCity.uncatalogued(fan.city(), slug)));
    }
}
