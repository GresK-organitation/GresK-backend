package com.gresk.modules.account.application.command;

import com.gresk.shared.domain.Role;
import lombok.Builder;
import com.gresk.shared.domain.FileUpload;

import java.util.Set;

@Builder
public record RegisterUserAccountCommand(
        String email,
        String rawPassword,
        String name,
        String description,
        String city,
        Set<String> musicGenres,
        FileUpload avatar
) {
    public Set<Role> roles() {
        return Set.of(Role.USER);
    }
}