package com.gresk.modules.promoter.application.port.in;

import com.gresk.modules.promoter.application.dto.CityDemandLeadDTO;
import com.gresk.modules.promoter.application.query.BringThemBoardQuery;

import java.util.List;

public interface GetBringThemBoardPort {
    List<CityDemandLeadDTO> execute(BringThemBoardQuery query);
}
