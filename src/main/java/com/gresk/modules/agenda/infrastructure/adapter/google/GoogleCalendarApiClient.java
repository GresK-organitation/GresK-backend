package com.gresk.modules.agenda.infrastructure.adapter.google;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "google-calendar-api", url = "${gresk.agenda.google-calendar.api-url}")
interface GoogleCalendarApiClient {

    @GetMapping("/calendar/v3/calendars/primary/events?singleEvents=true&showDeleted=true")
    GoogleCalendarDto.EventPage events(@RequestHeader("Authorization") String bearer, @RequestParam("syncToken") String syncToken,
                                       @RequestParam("timeMin") String timeMin, @RequestParam("pageToken") String pageToken);

    @PostMapping("/calendar/v3/calendars/primary/events")
    GoogleCalendarDto.Event insert(@RequestHeader("Authorization") String bearer, @RequestBody GoogleCalendarDto.Event event);

    @PostMapping("/calendar/v3/calendars/primary/events/watch")
    GoogleCalendarDto.Watch watch(@RequestHeader("Authorization") String bearer, @RequestBody GoogleCalendarDto.WatchRequest request);

    @PostMapping("/calendar/v3/channels/stop")
    void stop(@RequestHeader("Authorization") String bearer, @RequestBody GoogleCalendarDto.StopRequest request);

    @GetMapping("/oauth2/v2/userinfo")
    GoogleCalendarDto.Account account(@RequestHeader("Authorization") String bearer);
}
