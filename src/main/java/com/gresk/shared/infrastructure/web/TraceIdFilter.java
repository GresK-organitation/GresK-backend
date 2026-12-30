package com.gresk.shared.infrastructure.web;

import com.gresk.shared.infrastructure.logging.LogContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Da a cada petición un {@code traceId}: lo pone en el MDC (y con él en todas las líneas del log) y en
 * la cabecera {@code X-Trace-Id}. Va antes que Spring Security para que también lo lleven los 401 y 403.
 *
 * <p>Siempre se genera aquí: aceptar el del cliente permitiría falsear el rastro de otra petición.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String traceId = TraceId.generate();
        MDC.put(TraceId.MDC_KEY, traceId);
        response.setHeader(TraceId.HEADER, traceId);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(TraceId.MDC_KEY);
            MDC.remove(LogContext.USER);
        }
    }
}
