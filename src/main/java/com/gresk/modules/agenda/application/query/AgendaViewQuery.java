package com.gresk.modules.agenda.application.query;

import com.gresk.modules.agenda.application.dto.AgendaItemType;
import com.gresk.modules.agenda.domain.model.valueobject.AgendaPeriod;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

/** @param types vacío para todos */
public record AgendaViewQuery(UUID promoterId, AgendaPeriod period, Set<AgendaItemType> types) {

    public AgendaViewQuery {
        types = types == null || types.isEmpty() ? EnumSet.allOf(AgendaItemType.class) : Set.copyOf(types);
    }
}
