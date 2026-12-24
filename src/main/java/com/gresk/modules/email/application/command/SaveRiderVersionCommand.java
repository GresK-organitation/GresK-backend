package com.gresk.modules.email.application.command;

import java.util.Map;
import java.util.UUID;

public record SaveRiderVersionCommand(UUID eventId, UUID promoterId, Map<String, Object> riderData, String notes) {}
