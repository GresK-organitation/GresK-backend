package com.gresk.shared.infrastructure.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.shared.domain.exception.DomainException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;

/** Escribe un error de la API desde un filtro, donde {@link GlobalExceptionHandler} no llega. */
@Component
@RequiredArgsConstructor
public class ProblemWriter {

    private final ProblemDetails problems;
    private final ObjectMapper objectMapper;

    public void write(HttpServletRequest request, HttpServletResponse response, HttpStatus status, String code)
            throws IOException {
        write(request, response, problems.of(status, code));
    }

    public void write(HttpServletRequest request, HttpServletResponse response, DomainException ex) throws IOException {
        write(request, response, problems.of(ex));
    }

    private void write(HttpServletRequest request, HttpServletResponse response, ProblemDetail problem) throws IOException {
        problem.setInstance(URI.create(request.getRequestURI()));
        response.setStatus(problem.getStatus());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getOutputStream(), problem);
    }
}
