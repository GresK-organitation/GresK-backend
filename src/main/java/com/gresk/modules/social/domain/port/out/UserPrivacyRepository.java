package com.gresk.modules.social.domain.port.out;

import com.gresk.modules.user.domain.model.UserId;

public interface UserPrivacyRepository {
    boolean isPrivate(UserId userId);
    void setPrivate(UserId userId, boolean isPrivate);
}
