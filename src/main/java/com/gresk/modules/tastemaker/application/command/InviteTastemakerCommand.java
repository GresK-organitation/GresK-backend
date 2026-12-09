package com.gresk.modules.tastemaker.application.command;

public record InviteTastemakerCommand(String accountId, String type, String displayName, String bio) {
}
