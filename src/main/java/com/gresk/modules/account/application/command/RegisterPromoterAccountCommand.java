package com.gresk.modules.account.application.command;

import lombok.Builder;
import com.gresk.shared.domain.FileUpload;

import java.util.Set;

@Builder
public record RegisterPromoterAccountCommand(
        String email,
        String rawPassword,
        String companyName,
        String country,
        String street,
        String city,
        String description,
        Set<String> musicalGenres,
        FileUpload logo,
        String phone,
        String website
) {
}
