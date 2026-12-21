package com.gresk.modules.social.domain.port.out;

import com.gresk.shared.domain.id.UserId;

public interface UserPrivacyRepository {
    boolean isPrivate(UserId userId);
    void setPrivate(UserId userId, boolean isPrivate);
}
