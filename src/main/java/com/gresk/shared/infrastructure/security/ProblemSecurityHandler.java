package com.gresk.shared.infrastructure.security;

import com.gresk.shared.infrastructure.web.ErrorCodes;
import com.gresk.shared.infrastructure.web.ProblemWriter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Los 401 y 403 que decide Spring Security antes de llegar a un controller, con el mismo formato que el resto
 * de errores de la API: sin sesión o con el token caducado, 401; con sesión pero sin permiso, 403.
 */
@Component
@RequiredArgsConstructor
public class ProblemSecurityHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ProblemWriter problems;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException ex)
            throws IOException {
        problems.write(request, response, HttpStatus.UNAUTHORIZED, ErrorCodes.AUTHENTICATION_REQUIRED);
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException ex)
            throws IOException {
        problems.write(request, response, HttpStatus.FORBIDDEN, ErrorCodes.ACCESS_DENIED);
    }
}
