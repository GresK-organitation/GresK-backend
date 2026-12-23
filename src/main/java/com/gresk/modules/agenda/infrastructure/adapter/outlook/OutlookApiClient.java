package com.gresk.modules.agenda.infrastructure.adapter.outlook;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URI;

@FeignClient(name = "outlook-api", url = "${gresk.agenda.outlook.graph-url}")
interface OutlookApiClient {

    @GetMapping("/me/calendarView/delta")
    OutlookDto.EventPage events(@RequestHeader("Authorization") String bearer, @RequestParam("startDateTime") String from,
                                @RequestParam("endDateTime") String to);

    /** Graph da la dirección completa de la página siguiente. */
    @GetMapping
    OutlookDto.EventPage events(URI link, @RequestHeader("Authorization") String bearer);

    @PostMapping("/me/events")
    OutlookDto.Event insert(@RequestHeader("Authorization") String bearer, @RequestBody OutlookDto.NewEvent event);

    @PostMapping("/subscriptions")
    OutlookDto.Subscription subscribe(@RequestHeader("Authorization") String bearer, @RequestBody OutlookDto.NewSubscription subscription);

    @DeleteMapping("/subscriptions/{id}")
    void unsubscribe(@RequestHeader("Authorization") String bearer, @PathVariable("id") String id);

    @GetMapping("/me")
    OutlookDto.Account account(@RequestHeader("Authorization") String bearer);
}
