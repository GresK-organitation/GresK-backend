package com.gresk.shared.infrastructure.web;

import com.gresk.shared.infrastructure.config.SecurityConfig;
import com.gresk.shared.infrastructure.ratelimit.RateLimitFilter;
import com.gresk.shared.infrastructure.ratelimit.RateLimits;
import com.gresk.shared.infrastructure.security.JwtAuthenticationFilter;
import com.gresk.shared.infrastructure.security.ProblemSecurityHandler;
import com.gresk.shared.domain.exception.BusinessRuleException;
import com.gresk.shared.domain.exception.ConflictException;
import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;
import com.gresk.shared.domain.exception.ForbiddenException;
import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.exception.UnauthorizedException;
import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.shared.infrastructure.config.I18nConfig;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validation;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
@ContextConfiguration(classes = {
        GlobalExceptionHandlerTest.FailingController.class, GlobalExceptionHandler.class, ProblemDetails.class,
        TraceIdFilter.class, I18nConfig.class})
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, RateLimitFilter.class, RateLimits.class, RequestSizeFilter.class,
        ProblemWriter.class, ProblemSecurityHandler.class})
@ActiveProfiles("test")
@WithMockUser(roles = "USER")
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mvc;

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "validation,     400, SAMPLE_VALIDATION",
            "unauthorized,   401, SAMPLE_UNAUTHORIZED",
            "forbidden,      403, SAMPLE_FORBIDDEN",
            "not-found,      404, SAMPLE_NOT_FOUND",
            "conflict,       409, SAMPLE_CONFLICT",
            "business-rule,  422, SAMPLE_BUSINESS_RULE",
            "optimistic,     409, CONCURRENT_MODIFICATION",
            "integrity,      409, DATA_CONFLICT",
            "upload-size,    413, FILE_TOO_LARGE",
            "multipart,      400, MALFORMED_REQUEST",
            "argument,       400, INVALID_ARGUMENT",
            "constraint,     400, VALIDATION_FAILED",
            "unexpected,     500, INTERNAL_ERROR"})
    void cada_excepcion_tiene_su_estado_y_su_codigo(String path, int status, String code) throws Exception {
        expectProblem(mvc.perform(get("/test/" + path)), status, code)
                .andExpect(jsonPath("$.instance").value("/test/" + path));
    }

    @ParameterizedTest
    @EnumSource(ErrorCategory.class)
    void toda_categoria_tiene_estado_y_titulo_en_espanol(ErrorCategory category) throws Exception {
        mvc.perform(get("/test/category/" + category))
                .andExpect(status().is(ProblemDetails.statusOf(category).value()))
                .andExpect(jsonPath("$.title").value(not(equalTo("Error"))));
    }

    @Test
    void el_detalle_sale_del_fichero_de_mensajes_con_sus_argumentos() throws Exception {
        mvc.perform(get("/test/translated").header("Accept-Language", "en-US"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("El aforo pedido (900) supera el máximo del recinto (500)."))
                .andExpect(jsonPath("$.type").value("urn:gresk:error:venue-capacity-exceeded"))
                .andExpect(jsonPath("$.extra").value("dato"));
    }

    @Test
    void sin_texto_para_el_codigo_se_usa_el_mensaje_de_la_excepcion() throws Exception {
        mvc.perform(get("/test/conflict")).andExpect(jsonPath("$.detail").value("Mensaje de la excepción"));
    }

    @Test
    void ni_el_error_inesperado_ni_el_de_base_de_datos_filtran_detalles_internos() throws Exception {
        mvc.perform(get("/test/unexpected")).andExpect(content().string(not(containsString("secreto"))));
        mvc.perform(get("/test/integrity")).andExpect(content().string(not(containsString("insert into"))));
        mvc.perform(get("/test/argument")).andExpect(content().string(not(containsString("com.gresk"))));
    }

    @Test
    void la_validacion_del_cuerpo_dice_que_campo_falla() throws Exception {
        expectProblem(mvc.perform(post("/test/body").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\",\"amount\":1}")),
                400, "VALIDATION_FAILED")
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].message").value("no debe estar vacío"));
    }

    @Test
    void la_validacion_de_un_parametro_dice_cual_falla() throws Exception {
        expectProblem(mvc.perform(get("/test/param").param("size", "500")), 400, "VALIDATION_FAILED")
                .andExpect(jsonPath("$.errors[0].field").value("size"));
    }

    @Test
    void un_cuerpo_ilegible_es_un_400() throws Exception {
        expectProblem(mvc.perform(post("/test/body").contentType(MediaType.APPLICATION_JSON).content("{mal")),
                400, "MALFORMED_REQUEST");
        expectProblem(mvc.perform(post("/test/body").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"a\",\"amount\":\"x\"}")),
                400, "MALFORMED_REQUEST")
                .andExpect(jsonPath("$.errors[0].field").value("amount"));
    }

    @Test
    void un_value_object_que_rechaza_el_json_conserva_su_codigo() throws Exception {
        expectProblem(mvc.perform(post("/test/value-object").contentType(MediaType.APPLICATION_JSON).content("{\"value\":\"\"}")),
                400, "SAMPLE_VALIDATION");
    }

    @Test
    void falta_un_parametro_o_una_parte() throws Exception {
        expectProblem(mvc.perform(get("/test/param")), 400, "MISSING_PARAMETER")
                .andExpect(jsonPath("$.errors[0].field").value("size"));
        expectProblem(mvc.perform(multipart("/test/part")), 400, "MISSING_PARAMETER")
                .andExpect(jsonPath("$.errors[0].field").value("file"));
    }

    @Test
    void un_parametro_del_tipo_equivocado_es_un_400() throws Exception {
        expectProblem(mvc.perform(get("/test/id/no-es-un-uuid")), 400, "INVALID_PARAMETER")
                .andExpect(jsonPath("$.errors[0].field").value("id"));
    }

    @Test
    void ruta_metodo_y_formato_que_no_existen() throws Exception {
        expectProblem(mvc.perform(get("/no-existe")), 404, "RESOURCE_NOT_FOUND");
        expectProblem(mvc.perform(delete("/test/conflict")), 405, "METHOD_NOT_ALLOWED");
        expectProblem(mvc.perform(post("/test/body").contentType(MediaType.TEXT_PLAIN).content("x")), 415, "UNSUPPORTED_MEDIA_TYPE");
    }

    @Test
    void sin_el_rol_necesario_es_un_403() throws Exception {
        expectProblem(mvc.perform(get("/test/admin")), 403, "ACCESS_DENIED");
    }

    @Test
    @WithAnonymousUser
    @DisplayName("sin sesión es un 401 con el mismo formato, venga del filtro o de @PreAuthorize")
    void sin_sesion_es_un_401() throws Exception {
        expectProblem(mvc.perform(get("/test/conflict")), 401, "AUTHENTICATION_REQUIRED")
                .andExpect(jsonPath("$.instance").value("/test/conflict"));
        expectProblem(mvc.perform(get("/api/v1/auth/test-admin")), 401, "AUTHENTICATION_REQUIRED");
    }

    private static ResultActions expectProblem(ResultActions result, int status, String code) throws Exception {
        String traceId = result.andReturn().getResponse().getHeader(TraceId.HEADER);
        return result
                .andExpect(status().is(status))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(header().string(TraceId.HEADER, matchesPattern("[0-9a-f]{32}")))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.code").value(code))
                .andExpect(jsonPath("$.type").isNotEmpty())
                .andExpect(jsonPath("$.title").isNotEmpty())
                .andExpect(jsonPath("$.detail").isNotEmpty())
                .andExpect(jsonPath("$.traceId").value(traceId));
    }

    record Body(@NotBlank String name, int amount) {}

    record Guarded(String value) {
        Guarded {
            if (value.isBlank()) throw new ValidationException("SAMPLE_VALIDATION", "Mensaje de la excepción");
        }
    }

    static class CapacityException extends DomainException {
        CapacityException() {
            super(ErrorCategory.BUSINESS_RULE, "VENUE_CAPACITY_EXCEEDED", "too many", 900, 500);
        }

        @Override
        public Map<String, Object> getDetails() {
            return Map.of("extra", "dato");
        }
    }

    @RestController
    @RequestMapping
    static class FailingController {

        private static final String MESSAGE = "Mensaje de la excepción";

        @GetMapping("/test/validation") void validation() { throw new ValidationException("SAMPLE_VALIDATION", MESSAGE); }
        @GetMapping("/test/unauthorized") void unauthorized() { throw new UnauthorizedException("SAMPLE_UNAUTHORIZED", MESSAGE); }
        @GetMapping("/test/forbidden") void forbidden() { throw new ForbiddenException("SAMPLE_FORBIDDEN", MESSAGE); }
        @GetMapping("/test/not-found") void notFound() { throw new NotFoundException("SAMPLE_NOT_FOUND", MESSAGE); }
        @GetMapping("/test/conflict") void conflict() { throw new ConflictException("SAMPLE_CONFLICT", MESSAGE); }
        @GetMapping("/test/business-rule") void businessRule() { throw new BusinessRuleException("SAMPLE_BUSINESS_RULE", MESSAGE); }
        @GetMapping("/test/translated") void translated() { throw new CapacityException(); }
        @GetMapping("/test/optimistic") void optimistic() { throw new OptimisticLockingFailureException("fila 3"); }
        @GetMapping("/test/integrity") void integrity() { throw new DataIntegrityViolationException("insert into users"); }
        @GetMapping("/test/upload-size") void uploadSize() { throw new MaxUploadSizeExceededException(1); }
        @GetMapping("/test/multipart") void multipart() { throw new MultipartException("Failed to parse multipart servlet request"); }
        @GetMapping("/test/argument") void argument() { throw new IllegalArgumentException("No enum constant com.gresk.X"); }
        @GetMapping("/test/unexpected") void unexpected() { throw new IllegalStateException("secreto interno"); }

        @GetMapping("/test/category/{category}")
        void category(@PathVariable ErrorCategory category) {
            throw new DomainException(category, "SAMPLE", MESSAGE) {};
        }

        @GetMapping("/test/constraint")
        void constraint() {
            try (var factory = Validation.buildDefaultValidatorFactory()) {
                throw new ConstraintViolationException(factory.getValidator().validate(new Body("", 1)));
            }
        }

        @PostMapping("/test/body") void body(@Valid @RequestBody Body body) {}
        @PostMapping("/test/value-object") void valueObject(@RequestBody Guarded body) {}
        @GetMapping("/test/param") void param(@RequestParam @Max(100) int size) {}
        @PostMapping("/test/part") void part(@RequestPart MultipartFile file) {}
        @GetMapping("/test/id/{id}") void id(@PathVariable UUID id) {}
        @GetMapping({"/test/admin", "/api/v1/auth/test-admin"}) @PreAuthorize("hasRole('ADMIN')") void admin() {}
    }
}
