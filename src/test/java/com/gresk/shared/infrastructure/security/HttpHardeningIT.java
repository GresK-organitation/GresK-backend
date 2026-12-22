package com.gresk.shared.infrastructure.security;

import com.gresk.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Cabeceras, CORS, Actuator, límites y webhooks con la configuración real. */
class HttpHardeningIT extends AbstractIntegrationTest {

    private static final String FRONTEND = "http://localhost:3000";

    @Autowired private MockMvc mvc;

    @Test
    void todaRespuestaLlevaLasCabecerasDeSeguridad() throws Exception {
        mvc.perform(get("/api/v1/events").secure(true))
                .andExpect(header().string("Strict-Transport-Security", "max-age=31536000 ; includeSubDomains"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Referrer-Policy", "no-referrer"))
                .andExpect(header().string("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'"));
    }

    @Test
    void swaggerTieneSuPropiaPolitica() throws Exception {
        mvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")));
    }

    @Test
    void soloElFrontendConfiguradoPuedeLlamarConCredenciales() throws Exception {
        mvc.perform(preflight(FRONTEND, "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, FRONTEND))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));
        mvc.perform(preflight("https://otra-web.vercel.app", "content-type")).andExpect(status().isForbidden());
        mvc.perform(preflight(FRONTEND, "x-cabecera-inventada"))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS));
    }

    @Test
    void deActuatorSoloEsPublicaLaSaludDelDespliegue() throws Exception {
        mvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk());
        mvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk());
        mvc.perform(get("/actuator/health")).andExpect(status().isUnauthorized());
        mvc.perform(get("/actuator/metrics")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "PROMOTER")
    void unaPromotoraNoVeLasMetricas() throws Exception {
        mvc.perform(get("/actuator/metrics")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void elEquipoSi() throws Exception {
        mvc.perform(get("/actuator/metrics")).andExpect(status().isOk());
    }

    @Test
    void pasadoElLimiteResponde429ConElTiempoDeEsperaYSoloAEsaIp() throws Exception {
        for (int i = 0; i < 30; i++) {
            mvc.perform(share("203.0.113.7")).andExpect(status().is(org.hamcrest.Matchers.not(429)));
        }
        mvc.perform(share("203.0.113.7").header(HttpHeaders.ORIGIN, FRONTEND))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists(HttpHeaders.RETRY_AFTER))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, FRONTEND))
                .andExpect(jsonPath("$.code").value("TOO_MANY_REQUESTS"))
                .andExpect(jsonPath("$.traceId").exists());
        mvc.perform(share("203.0.113.8")).andExpect(status().is(org.hamcrest.Matchers.not(429)));
    }

    @Test
    void unCuerpoEnormeSeRechazaSinLeerlo() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(APPLICATION_JSON).content(new byte[1024 * 1024 + 1]))
                .andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.code").value("REQUEST_TOO_LARGE"));
    }

    @Test
    void losWebhooksSinCredencialesValidasRecibenUn401() throws Exception {
        mvc.perform(post("/api/v1/email/gmail/webhook").param("token", "inventado")
                        .contentType(APPLICATION_JSON).content("{\"message\":{\"data\":\"e30=\"}}"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("INVALID_WEBHOOK_CREDENTIALS"));
        mvc.perform(post("/api/v1/agenda/calendar-sync/webhook/google")
                        .header("X-Goog-Channel-ID", "canal-desconocido").header("X-Goog-Channel-Token", "inventado"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/agenda/calendar-sync/webhook/outlook").contentType(APPLICATION_JSON)
                        .content("{\"value\":[{\"subscriptionId\":\"desconocida\",\"clientState\":\"inventado\"}]}"))
                .andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @ValueSource(strings = {"handshake-token-123"})
    void outlookRecibeElEcoAlCrearLaSuscripcion(String token) throws Exception {
        mvc.perform(post("/api/v1/agenda/calendar-sync/webhook/outlook").param("validationToken", token))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("text/plain")));
    }

    private static org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder preflight(String origin, String headers) {
        return options("/api/v1/auth/refresh").header(HttpHeaders.ORIGIN, origin)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, headers);
    }

    private static org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder share(String ip) {
        return post("/api/v1/music-dna/cards/no-existe/shares").with(request -> {
            request.setRemoteAddr(ip);
            return request;
        });
    }
}
