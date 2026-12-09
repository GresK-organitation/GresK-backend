package com.gresk.modules.social.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

public record SetPrivacyRequest(@NotNull Boolean isPrivate) {}
