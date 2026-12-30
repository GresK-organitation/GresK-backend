package com.gresk.modules.agenda.application.dto;

import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.AgendaEntryId;
import com.gresk.modules.event.api.EventView;

import java.time.Duration;
import java.time.Instant;

/** Una línea de la agenda: exactamente uno de los dos. */
public sealed interface AgendaItem {

    /** {@code null} en un concierto en borrador sin fecha. */
    Instant startAt();

    /**
     * Una entrada o una repetición de una serie.
     *
     * @param seriesId la serie de la que sale; {@code null} si no se repite
     */
    record Entry(AgendaEntry entry, Instant startAt, Instant endAt, AgendaEntryId seriesId) implements AgendaItem {

        public static Entry single(AgendaEntry entry) {
            return new Entry(entry, entry.getDetails().startAt(), entry.getDetails().endAt(), entry.getSeriesId());
        }

        /** Dura lo mismo que la primera. */
        public static Entry occurrence(AgendaEntry series, Instant startAt) {
            Instant end = series.getDetails().endAt();
            return new Entry(series, startAt, end == null ? null : startAt.plus(Duration.between(series.getDetails().startAt(), end)),
                    series.getId());
        }
    }

    record Concert(EventView event) implements AgendaItem {

        @Override
        public Instant startAt() {
            return event.date();
        }
    }
}
