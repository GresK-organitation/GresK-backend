package com.gresk.architecture;

import com.gresk.shared.infrastructure.config.SecurityConfig;
import com.gresk.shared.infrastructure.security.JwtAuthenticationFilter;
import com.gresk.shared.infrastructure.security.ProblemSecurityHandler;
import com.gresk.shared.infrastructure.web.ProblemDetails;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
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
 * <p>Los que hoy no cumplen (solo exigen sesión iniciada, sin rol) están en {@link #SIN_ROL_DECLARADO}.
 * La lista debe coincidir exactamente: no se añaden endpoints y, al corregir uno, se borra su línea.
 * Los controllers se registran como beans perezosos, así que no hace falta base de datos.
 */
@SpringJUnitWebConfig(EndpointSecurityInventoryTest.WebLayer.class)
@TestPropertySource(properties = {
        "jwt.secret=test-secret-key-with-enough-length-0123456789",
        "gresk.cors.allowed-origins=http://localhost:3000"
})
class EndpointSecurityInventoryTest {

    private static final Set<String> SIN_ROL_DECLARADO = Set.of(
            "GET /api/v1/discovery/artists",
            "GET /api/v1/discovery/artists/{artistId}",
            "GET /api/v1/discovery/bring-them/artists/{artistId}/heatmap",
            "GET /api/v1/discovery/bring-them/artists/{artistId}/summary",
            "GET /api/v1/discovery/proximity/nearby",
            "GET /api/v1/promoters/me",
            "PUT /api/v1/promoters/me",
            "GET /api/v1/promoters/me/artists/recent",
            "GET /api/v1/promoters/me/bring-them/demand",
            "GET /api/v1/promoters/me/dashboard",
            "GET /api/v1/promoters/me/events",
            "PATCH /api/v1/promoters/me/logo",
            "GET /api/v1/public/epk/{token}",
            "PUT /api/v1/users/me",
            "PATCH /api/v1/users/me/avatar",
            "GET /api/v1/users/me/dashboard"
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

        assertThat(sinDeclarar).containsExactlyInAnyOrderElementsOf(SIN_ROL_DECLARADO);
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
    @Import({SecurityConfig.class, JwtAuthenticationFilter.class, ProblemSecurityHandler.class, ProblemDetails.class, JacksonAutoConfiguration.class})
    @ComponentScan(basePackages = "com.gresk", lazyInit = true, useDefaultFilters = false,
            includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = RestController.class),
            excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = ".*Test\\$.*"))   // controllers de prueba
    static class WebLayer {}
}
