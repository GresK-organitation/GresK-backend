package com.gresk.modules.discovery.application.port.in.demand;

import com.gresk.modules.discovery.application.dto.MyDemand;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;

/** Si una persona ha pedido a un artista y en qué puesto está su ciudad. */
public interface GetMyDemandUseCase {

    MyDemand execute(ArtistId artistId, UserId userId);
}
