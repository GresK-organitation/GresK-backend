package com.gresk.modules.promoter.application.port.in;

import com.gresk.modules.promoter.application.query.BringThemBoardQuery;
import com.gresk.modules.promoter.domain.model.CityDemandLead;

import java.util.List;

/** Los artistas más pedidos por los fans de una ciudad. */
public interface GetBringThemBoardUseCase {

    List<CityDemandLead> execute(BringThemBoardQuery query);
}
