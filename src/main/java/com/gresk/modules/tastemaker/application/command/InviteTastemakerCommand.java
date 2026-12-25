package com.gresk.modules.tastemaker.application.command;

import com.gresk.modules.tastemaker.domain.model.TastemakerType;

import java.util.UUID;

public record InviteTastemakerCommand(UUID accountId, TastemakerType type, String displayName, String bio) {}
