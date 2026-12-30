package com.gresk.modules.event.application.port.in;

import com.gresk.modules.event.application.query.HeatmapQuery;
import com.gresk.modules.event.domain.model.HeatmapDay;

import java.util.List;

/** Cuántos eventos tiene la promotora cada día de un mes y qué parte del aforo ha vendido de media. */
public interface GetHeatmapUseCase {

    List<HeatmapDay> execute(HeatmapQuery query);
}
