package com.gresk.modules.social.application.port.in;

import com.gresk.modules.social.application.dto.FollowOutcome;

import java.util.UUID;

/** Sigue a una persona o, si su cuenta es privada, le pide permiso. Repetirlo no cambia nada. */
public interface RequestFollowUseCase {

    FollowOutcome execute(UUID requesterId, UUID targetId);
}
