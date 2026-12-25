package com.gresk.modules.booking.application.port.in;

import com.gresk.modules.booking.application.dto.VenueSchedule;
import com.gresk.modules.booking.application.query.VenueGanttQuery;

import java.util.List;

public interface GetVenueGanttUseCase {

    List<VenueSchedule> execute(VenueGanttQuery query);
}
