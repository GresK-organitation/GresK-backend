package com.gresk.modules.event.application.command;

import java.util.UUID;

public record UpdateEventCommand(UUID eventId, UUID promoterId, EventSheet sheet) {}
