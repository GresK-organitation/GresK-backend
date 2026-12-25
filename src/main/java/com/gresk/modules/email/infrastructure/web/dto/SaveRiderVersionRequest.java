package com.gresk.modules.email.infrastructure.web.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record SaveRiderVersionRequest(@NotEmpty @Size(max = 500) Map<String, Object> riderData, @Size(max = 5000) String notes) {}
