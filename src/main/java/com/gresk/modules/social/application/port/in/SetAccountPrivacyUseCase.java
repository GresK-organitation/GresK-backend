package com.gresk.modules.social.application.port.in;

import java.util.UUID;

/** Hace privada o pública mi cuenta. Quien ya me sigue me sigue viendo. */
public interface SetAccountPrivacyUseCase {

    void execute(UUID userId, boolean isPrivate);
}
