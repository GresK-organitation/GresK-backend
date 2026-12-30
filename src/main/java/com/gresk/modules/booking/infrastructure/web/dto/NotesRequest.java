package com.gresk.modules.booking.infrastructure.web.dto;

import jakarta.validation.constraints.Size;

public record NotesRequest(@Size(max = 2000) String notes) {}
