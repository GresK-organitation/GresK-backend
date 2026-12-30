package com.gresk.support;

import com.gresk.shared.infrastructure.config.I18nConfig;
import com.gresk.shared.infrastructure.config.SecurityConfig;
import com.gresk.shared.infrastructure.ratelimit.RateLimitFilter;
import com.gresk.shared.infrastructure.ratelimit.RateLimits;
import com.gresk.shared.infrastructure.security.JwtAuthenticationFilter;
import com.gresk.shared.infrastructure.security.ProblemSecurityHandler;
import com.gresk.shared.infrastructure.web.GlobalExceptionHandler;
import com.gresk.shared.infrastructure.web.ProblemDetails;
import com.gresk.shared.infrastructure.web.ProblemWriter;
import com.gresk.shared.infrastructure.web.RequestSizeFilter;
import com.gresk.shared.infrastructure.web.TraceIdFilter;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.annotation.AliasFor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Prueba de un controller con la seguridad y los errores de verdad; los casos de uso van con {@code @MockitoBean}. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@WebMvcTest
@ContextConfiguration
@Import({GlobalExceptionHandler.class, ProblemDetails.class, TraceIdFilter.class, I18nConfig.class, SecurityConfig.class,
        JwtAuthenticationFilter.class, RateLimitFilter.class, RateLimits.class, RequestSizeFilter.class, ProblemWriter.class,
        ProblemSecurityHandler.class})
@ActiveProfiles("test")
public @interface WebSliceTest {

    /** El controller y los beans de su capa web. */
    @AliasFor(annotation = ContextConfiguration.class, attribute = "classes")
    Class<?>[] value();
}
