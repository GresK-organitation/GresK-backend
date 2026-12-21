package com.gresk.shared.infrastructure.security;

import com.gresk.shared.domain.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class SecurityContextService {

    public UUID currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !(auth.getPrincipal() instanceof String principalStr)) {
            throw new UnauthorizedException("AUTHENTICATION_REQUIRED", "Invalid security principal");
        }

        try {
            return UUID.fromString(principalStr);
        } catch (IllegalArgumentException e) {
            throw new UnauthorizedException("AUTHENTICATION_REQUIRED", "Invalid principal UUID: " + principalStr);
        }
    }
}
