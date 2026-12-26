package com.gresk.modules.promoter.application.port.in;

import com.gresk.modules.promoter.domain.model.CityDemandMilestone;

import java.util.List;
import java.util.UUID;

/** Los hitos de votos del último mes que le interesan a una promotora: los de su ciudad y los de sus artistas en cualquiera. */
public interface GetDemandMilestonesUseCase {

    /** @return el más reciente primero, y solo el mayor de cada artista en cada ciudad */
    List<CityDemandMilestone> execute(UUID promoterId);
}
