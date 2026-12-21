package com.gresk.modules.user.domain.port.in;

import com.gresk.shared.domain.FileUpload;

import java.util.UUID;

public interface UpdateUserAvatarUseCase {
    void execute(UUID userId, FileUpload file);
}
