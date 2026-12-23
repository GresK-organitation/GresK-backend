package com.gresk.modules.rider.infrastructure.web.dto;

import com.gresk.modules.rider.api.FulfillmentSource;
import jakarta.validation.constraints.NotNull;

public record SetFulfillmentRequest(@NotNull FulfillmentSource fulfillmentSource) {}
