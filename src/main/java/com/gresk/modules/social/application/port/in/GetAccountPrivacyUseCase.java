package com.gresk.modules.social.application.port.in;

import java.util.UUID;

/** Si mi cuenta es privada. Quien no lo ha elegido nunca la tiene pública. */
public interface GetAccountPrivacyUseCase {

    boolean isPrivate(UUID userId);
}
