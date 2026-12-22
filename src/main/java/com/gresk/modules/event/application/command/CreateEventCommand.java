package com.gresk.modules.event.application.command;

import java.time.Instant;
import java.util.UUID;

/** @param discount {@code null} si se crea sin rebaja preparada */
public record CreateEventCommand(UUID promoterId, EventSheet sheet, Instant revealAt, FlashDealCommand discount) {

    public record FlashDealCommand(Integer hoursThreshold, Integer percent) {}
}
