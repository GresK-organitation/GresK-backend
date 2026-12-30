package com.gresk.architecture;

import com.gresk.shared.infrastructure.config.SecurityConfig;
import com.gresk.shared.infrastructure.ratelimit.RateLimitFilter;
import com.gresk.shared.infrastructure.ratelimit.RateLimits;
import com.gresk.shared.infrastructure.security.JwtAuthenticationFilter;
import com.gresk.shared.infrastructure.security.ProblemSecurityHandler;
import com.gresk.shared.infrastructure.web.ProblemDetails;
import com.gresk.shared.infrastructure.web.ProblemWriter;
import com.gresk.shared.infrastructure.web.RequestSizeFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.convert.ApplicationConversionService;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.Set;
import java.util.TreeSet;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Cada endpoint declara su rol con {@code @PreAuthorize} o es público en {@link SecurityConfig}.
 *
 * <p>Los públicos están además en {@link #PUBLICOS}: abrir uno nuevo obliga a añadirlo aquí y a justificarlo en
 * {@code docs/security.md}. Los controllers se registran como beans perezosos, así que no hace falta base de datos.
 */
@SpringJUnitWebConfig(classes = EndpointSecurityInventoryTest.WebLayer.class, initializers = ConfigDataApplicationContextInitializer.class)
@TestPropertySource(properties = {
        "jwt.secret=test-secret-key-with-enough-length-0123456789",
        "gresk.cors.allowed-origins=http://localhost:3000"
})
class EndpointSecurityInventoryTest {

    private static final Set<String> PUBLICOS = Set.of(
            // Registro y sesión
            "POST /api/v1/auth/register/user",
            "POST /api/v1/auth/register/promoter",
            "GET /api/v1/auth/check-email",
            "POST /api/v1/auth/login",
            "POST /api/v1/auth/refresh",
            "POST /api/v1/auth/logout",
            // Vueltas de OAuth y avisos de Google y Microsoft
            "GET /api/v1/email/gmail/callback",
            "POST /api/v1/email/gmail/webhook",
            "GET /api/v1/agenda/calendar-sync/{provider}/callback",
            "POST /api/v1/agenda/calendar-sync/webhook/google",
            "POST /api/v1/agenda/calendar-sync/webhook/outlook",
            // Catálogo
            "GET /api/v1/events",
            "GET /api/v1/events/last-minute",
            "GET /api/v1/events/{id}",
            "GET /api/v1/events/{eventId}/early-access",
            "GET /api/v1/tendencias/artists/most-reviewed",
            "GET /api/v1/tendencias/artists/top-rated",
            "GET /api/v1/tendencias/chronicles",
            "GET /api/v1/tendencias/events/highest-sell-through",
            "GET /api/v1/tendencias/events/most-discussed",
            "GET /api/v1/tendencias/genres/trending",
            "GET /api/v1/tendencias/venues/most-visited",
            // Enlaces para compartir
            "GET /api/v1/music-dna/cards/{shareToken}",
            "POST /api/v1/music-dna/cards/{shareToken}/shares",
            "GET /api/v1/contracts/public/{shareToken}",
            "GET /api/v1/riders/{riderId}/public/{token}",
            "GET /api/v1/public/epk/{token}"
    );

    @Autowired private RequestMappingHandlerMapping requestMappingHandlerMapping;
    @Autowired private SecurityFilterChain securityFilterChain;

    @Test
    @DisplayName("Todo endpoint tiene @PreAuthorize o está en la lista blanca pública")
    void cadaEndpointDeclaraSuSeguridad() {
        Set<String> sinDeclarar = new TreeSet<>();
        requestMappingHandlerMapping.getHandlerMethods().forEach((mapping, handler) -> {
            for (String pattern : mapping.getPatternValues()) {
                Set<RequestMethod> methods = mapping.getMethodsCondition().getMethods();
                assertThat(methods).as("%s no declara método HTTP", pattern).isNotEmpty();
                for (RequestMethod method : methods) {
                    if (!hasPreAuthorize(handler) && !isPublic(method, pattern)) {
                        sinDeclarar.add(method + " " + pattern);
                    }
                }
            }
        });

        assertThat(sinDeclarar).isEmpty();
    }

    @Test
    @DisplayName("Los endpoints públicos son exactamente estos")
    void losPublicosSonLosJustificados() {
        Set<String> publicos = new TreeSet<>();
        requestMappingHandlerMapping.getHandlerMethods().forEach((mapping, handler) -> {
            for (String pattern : mapping.getPatternValues()) {
                for (RequestMethod method : mapping.getMethodsCondition().getMethods()) {
                    if (!hasPreAuthorize(handler) && isPublic(method, pattern)) publicos.add(method + " " + pattern);
                }
            }
        });

        assertThat(publicos).containsExactlyInAnyOrderElementsOf(PUBLICOS);
    }

    @Test
    @DisplayName("El inventario ve los endpoints y distingue los públicos de los privados")
    void elInventarioNoEstaVacio() {
        assertThat(requestMappingHandlerMapping.getHandlerMethods()).hasSizeGreaterThan(100);
        assertThat(isPublic(RequestMethod.GET, "/api/v1/events")).isTrue();
        assertThat(isPublic(RequestMethod.POST, "/api/v1/events")).isFalse();
    }

    private static boolean hasPreAuthorize(HandlerMethod handler) {
        return AnnotatedElementUtils.hasAnnotation(handler.getMethod(), PreAuthorize.class)
                || AnnotatedElementUtils.hasAnnotation(handler.getBeanType(), PreAuthorize.class);
    }

    /** Pregunta a las reglas reales de {@link SecurityConfig} si un anónimo puede entrar. */
    private boolean isPublic(RequestMethod method, String pattern) {
        String path = pattern.replaceAll("\\{[^/]+}", "x");
        MockHttpServletRequest request = new MockHttpServletRequest(new MockServletContext(), method.name(), path);
        request.setServletPath(path);
        Authentication anonymous = new AnonymousAuthenticationToken(
                "test", "anonymous", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));
        AuthorizationFilter filter = securityFilterChain.getFilters().stream()
                .filter(AuthorizationFilter.class::isInstance).map(AuthorizationFilter.class::cast)
                .findFirst().orElseThrow();
        var result = filter.getAuthorizationManager().authorize(() -> anonymous, request);
        return result != null && result.isGranted();
    }

    @Configuration
    @EnableWebMvc
    @Import({SecurityConfig.class, JwtAuthenticationFilter.class, RateLimitFilter.class, RateLimits.class, RequestSizeFilter.class,
            ProblemWriter.class, ProblemSecurityHandler.class, ProblemDetails.class, JacksonAutoConfiguration.class})
    @ComponentScan(basePackages = "com.gresk", lazyInit = true, useDefaultFilters = false,
            includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = RestController.class),
            excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*Test\\$.*"))   // controllers de prueba
    static class WebLayer {

        /** El que registra Spring Boot: convierte duraciones y tamaños de {@code @Value}. */
        @Bean
        static ConversionService conversionService() {
            return ApplicationConversionService.getSharedInstance();
        }
    }
}
