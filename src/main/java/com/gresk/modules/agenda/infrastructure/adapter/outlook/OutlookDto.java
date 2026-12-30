package com.gresk.modules.agenda.infrastructure.adapter.outlook;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Lo que se usa de Microsoft Graph v1.0. Cualquier campo puede faltar. */
final class OutlookDto {

    private OutlookDto() {}

    record EventPage(List<Event> value, @JsonProperty("@odata.nextLink") String nextLink, @JsonProperty("@odata.deltaLink") String deltaLink) {}

    record Event(String id, String subject, Time start, Time end, boolean isAllDay, @JsonProperty("@odata.etag") String etag,
                 @JsonProperty("@removed") Object removed) {}

    /** Graph la da en UTC y sin zona, con siete decimales. */
    record Time(String dateTime, String timeZone) {

        private static final int SECONDS_LENGTH = 19;

        static Time at(Instant instant) {
            return new Time(instant.truncatedTo(ChronoUnit.SECONDS).toString().replace("Z", ""), "UTC");
        }

        Instant toInstant() {
            return dateTime == null ? null : Instant.parse(dateTime.substring(0, Math.min(SECONDS_LENGTH, dateTime.length())) + "Z");
        }
    }

    /** @param transactionId con el mismo, Graph no crea dos eventos */
    record NewEvent(String subject, Time start, Time end, String transactionId) {}

    record NewSubscription(String changeType, String notificationUrl, String resource, String expirationDateTime, String clientState) {}

    record Subscription(String id, Instant expirationDateTime) {}

    record Account(String mail, String userPrincipalName) {}
}
