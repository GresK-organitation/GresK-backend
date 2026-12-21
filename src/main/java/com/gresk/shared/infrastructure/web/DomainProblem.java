package com.gresk.shared.infrastructure.web;

import com.gresk.shared.domain.exception.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

/** Convierte una excepción de dominio con código en un ProblemDetail (RFC 9457). */
public final class DomainProblem {

    private DomainProblem() {}

    public static ProblemDetail of(HttpStatus status, DomainException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
        problem.setProperty("code", ex.getCode());
        return problem;
    }
}
