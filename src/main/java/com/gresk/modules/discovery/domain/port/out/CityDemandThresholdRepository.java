package com.gresk.modules.discovery.domain.port.out;

import com.gresk.modules.discovery.domain.model.demand.CityDemandThreshold;

/** Los hitos de votos que ha alcanzado cada artista en cada ciudad. */
public interface CityDemandThresholdRepository {

    /** @return {@code false} si ese hito ya estaba apuntado, aunque lo acabe de apuntar otra persona a la vez */
    boolean recordIfNew(CityDemandThreshold threshold);
}
