package com.gresk.modules.passport.application.command;

import java.util.UUID;

/** @param detail explicación libre, opcional */
public record RevokeStampCommand(UUID stampId, String reasonCode, String detail) {}
