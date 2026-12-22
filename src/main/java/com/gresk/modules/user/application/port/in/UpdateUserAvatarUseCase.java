package com.gresk.modules.user.application.port.in;

import com.gresk.shared.domain.FileUpload;

import java.util.UUID;

/** Un fan cambia su foto. */
public interface UpdateUserAvatarUseCase {

    void execute(UUID userId, FileUpload file);
}
