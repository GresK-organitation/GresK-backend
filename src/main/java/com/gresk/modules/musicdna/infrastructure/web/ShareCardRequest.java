package com.gresk.modules.musicdna.infrastructure.web;

import jakarta.validation.constraints.NotBlank;

public record ShareCardRequest(@NotBlank String channel) {}
