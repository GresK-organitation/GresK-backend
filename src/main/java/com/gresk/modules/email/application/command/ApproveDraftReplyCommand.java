package com.gresk.modules.email.application.command;

import java.util.UUID;

/** @param editedBody lo que se envía en lugar de lo que propuso la IA; null para enviarlo tal cual */
public record ApproveDraftReplyCommand(UUID draftId, UUID promoterId, String editedBody) {}
