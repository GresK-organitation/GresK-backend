package com.gresk.modules.social.domain.port.out;

import com.gresk.shared.domain.id.UserId;

import java.util.Collection;
import java.util.Set;

/** Qué cuentas son privadas. Quien nunca lo ha elegido la tiene pública. */
public interface UserPrivacyRepository {

    boolean isPrivate(UserId userId);

    /** Cuáles de esas cuentas son privadas. */
    Set<UserId> findPrivateAmong(Collection<UserId> userIds);

    void setPrivate(UserId userId, boolean isPrivate);
}
