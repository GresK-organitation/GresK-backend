package com.gresk.shared.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Predicate;

/**
 * Portada de Swagger, el token que piden los endpoints y un grupo por quién los usa.
 *
 * <p>El grupo sale del {@code @PreAuthorize} de cada endpoint, así que uno nuevo cae solo en el suyo. El que admite dos roles
 * sale en los dos grupos.
 */
@Configuration
public class OpenApiConfig {

    static final String BEARER = "bearerAuth";

    private static final String DESCRIPTION = """
            API de GresK, la plataforma de la cultura de salas de conciertos: una app para fans y un CRM para promotoras.

            - **Entrar:** `POST /api/v1/auth/login` devuelve un `accessToken`. Pégalo en **Authorize**. Dura 15 minutos.
            - **Grupos:** arriba a la derecha se elige público, fan, promotora o admin. En fan está lo que puede usar cualquiera con sesión.
            - **Errores:** `application/problem+json` (RFC 9457), con un `code` estable, un `traceId` y, si fallan los datos, `errors`.
            """;

    @Bean
    OpenAPI greskOpenApi(@Value("${gresk.api.version}") String version) {
        return new OpenAPI()
                .info(new Info().title("GresK API").version(version).description(DESCRIPTION)
                        .contact(new Contact().name("Equipo de GresK").url("https://github.com/GresK-organitation"))
                        .license(new License().name("Propietaria. Todos los derechos reservados")))
                .components(new Components().addSecuritySchemes(BEARER, new SecurityScheme().type(SecurityScheme.Type.HTTP)
                        .scheme("bearer").bearerFormat("JWT").description("El `accessToken` de `POST /api/v1/auth/login`")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER));
    }

    /** Los endpoints públicos no enseñan el candado. */
    @Bean
    OperationCustomizer publicOperationsWithoutToken() {
        return (operation, handler) -> access(handler.getMethod()) == null ? operation.security(List.of()) : operation;
    }

    @Bean
    GroupedOpenApi publicApi(OperationCustomizer publicOperationsWithoutToken) {
        return group("1-publico", "Público", access -> access == null, publicOperationsWithoutToken);
    }

    @Bean
    GroupedOpenApi fanApi(OperationCustomizer publicOperationsWithoutToken) {
        return group("2-fan", "Fan", access -> access != null && (access.contains("isAuthenticated") || access.contains("'USER'")),
                publicOperationsWithoutToken);
    }

    @Bean
    GroupedOpenApi promoterApi(OperationCustomizer publicOperationsWithoutToken) {
        return group("3-promotora", "Promotora", access -> access != null && access.contains("'PROMOTER'"), publicOperationsWithoutToken);
    }

    @Bean
    GroupedOpenApi adminApi(OperationCustomizer publicOperationsWithoutToken) {
        return group("4-admin", "Admin", access -> access != null && access.contains("'ADMIN'"), publicOperationsWithoutToken);
    }

    private static GroupedOpenApi group(String name, String displayName, Predicate<String> belongs, OperationCustomizer customizer) {
        return GroupedOpenApi.builder().group(name).displayName(displayName).pathsToMatch("/api/**")
                .addOpenApiMethodFilter(method -> belongs.test(access(method))).addOperationCustomizer(customizer).build();
    }

    /** @return la expresión de su {@code @PreAuthorize} o el de su clase; {@code null} si es público */
    private static String access(Method method) {
        PreAuthorize own = AnnotatedElementUtils.findMergedAnnotation(method, PreAuthorize.class);
        PreAuthorize declared = own != null ? own : AnnotatedElementUtils.findMergedAnnotation(method.getDeclaringClass(), PreAuthorize.class);
        return declared == null ? null : declared.value();
    }
}
