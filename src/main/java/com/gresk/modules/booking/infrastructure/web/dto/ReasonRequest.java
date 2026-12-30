package com.gresk.modules.booking.infrastructure.web.dto;

import jakarta.validation.constraints.Size;

public record ReasonRequest(@Size(max = 2000) String reason) {}
