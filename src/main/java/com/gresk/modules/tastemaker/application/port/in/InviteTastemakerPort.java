package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.application.command.InviteTastemakerCommand;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;

public interface InviteTastemakerPort {
    TastemakerProfile execute(InviteTastemakerCommand command);
}
