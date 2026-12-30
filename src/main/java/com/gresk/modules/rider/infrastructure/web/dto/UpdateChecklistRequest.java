package com.gresk.modules.rider.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

public record UpdateChecklistRequest(@Schema(description = "El rider nuevo. Sin él, se pone al día con el que ya tiene") UUID riderId) {}
