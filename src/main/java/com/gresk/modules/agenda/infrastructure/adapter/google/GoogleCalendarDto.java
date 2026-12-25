package com.gresk.modules.agenda.infrastructure.adapter.google;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

/** Lo que se usa de la Calendar API v3. Cualquier campo puede faltar. */
@JsonInclude(JsonInclude.Include.NON_NULL)
final class GoogleCalendarDto {

    private GoogleCalendarDto() {}

    record EventPage(List<Event> items, String nextPageToken, String nextSyncToken) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    record Event(String id, String status, String summary, String etag, Time start, Time end) {

        boolean isCancelled() {
            return "cancelled".equals(status);
        }
    }

    /** Con {@code date} si dura todo el día, y con {@code dateTime} si no. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record Time(String dateTime, String date) {

        static Time at(Instant instant) {
            return new Time(instant.toString(), null);
        }
    }

    record WatchRequest(String id, String type, String address, String token) {}

    /** @param expiration milisegundos desde 1970 */
    record Watch(String id, String resourceId, Long expiration) {}

    record StopRequest(String id, String resourceId) {}

    record Account(String email) {}
}
