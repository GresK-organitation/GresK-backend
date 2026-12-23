package com.gresk.modules.musicdna.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record ShareMusicDnaCardRequest(@NotBlank String channel) {}
