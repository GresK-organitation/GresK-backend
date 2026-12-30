package com.gresk.shared.infrastructure.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.support.AbstractIntegrationTest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.RegexPatternTypeFilter;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** El contrato que enseña Swagger: completo, repartido en grupos y con ejemplos que valen. */
class OpenApiIT extends AbstractIntegrationTest {

    private static final Set<String> METHODS = Set.of("get", "post", "put", "patch", "delete");
    private static final List<String> GROUPS = List.of("1-publico", "2-fan", "3-promotora", "4-admin");

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private Validator validator;

    @Test
    @DisplayName("La portada lleva título, versión, contacto, licencia y el token Bearer")
    void portada() throws Exception {
        JsonNode api = api("");

        assertThat(api.at("/info/title").asText()).isEqualTo("GresK API");
        assertThat(api.at("/info/version").asText()).matches("\\d+\\.\\d+\\.\\d+.*");
        assertThat(api.at("/info/description").asText()).contains("accessToken");
        assertThat(api.at("/info/contact/name").asText()).isNotBlank();
        assertThat(api.at("/info/license/name").asText()).contains("Propietaria");
        assertThat(api.at("/components/securitySchemes/bearerAuth/scheme").asText()).isEqualTo("bearer");
    }

    @Test
    @DisplayName("Todos los endpoints tienen etiqueta, resumen y respuestas explicadas")
    void todosDocumentados() throws Exception {
        List<String> incomplete = new ArrayList<>();
        forEachOperation(api(""), (name, operation) -> {
            boolean explained = !operation.path("responses").isEmpty();
            for (JsonNode response : operation.path("responses")) explained &= !response.path("description").asText().isBlank();
            if (operation.path("summary").asText().isBlank() || operation.path("tags").isEmpty() || !explained) incomplete.add(name);
        });

        assertThat(incomplete).isEmpty();
    }

    @Test
    @DisplayName("Cada endpoint está en algún grupo, y solo los del público van sin token")
    void grupos() throws Exception {
        Set<String> all = new TreeSet<>();
        forEachOperation(api(""), (name, operation) -> all.add(name));
        Set<String> grouped = new TreeSet<>();
        for (String group : GROUPS) {
            Set<String> own = new TreeSet<>();
            forEachOperation(api("/" + group), (name, operation) -> {
                own.add(name);
                boolean open = operation.has("security") && operation.path("security").isEmpty();
                assertThat(open).as("%s en %s", name, group).isEqualTo(group.equals("1-publico"));
            });
            assertThat(own).as(group).isNotEmpty();
            grouped.addAll(own);
        }

        assertThat(grouped).isEqualTo(all);
    }

    @Test
    @DisplayName("Los ejemplos de las peticiones se pueden enviar tal cual")
    void ejemplosValidos() throws Exception {
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new RegexPatternTypeFilter(Pattern.compile(".*\\.web\\.dto\\.\\w+Request")));
        int checked = 0;
        for (var candidate : scanner.findCandidateComponents("com.gresk.modules")) {
            Class<?> type = Class.forName(candidate.getBeanClassName());
            Schema schema = type.getAnnotation(Schema.class);
            if (schema == null || schema.example().isBlank()) continue;
            Object request = json.readerFor(type).with(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .readValue(schema.example());
            assertThat(validator.validate(request)).as(type.getSimpleName()).isEmpty();
            checked++;
        }

        assertThat(checked).isGreaterThanOrEqualTo(18);
    }

    @Test
    @DisplayName("No hay dos esquemas distintos con el mismo nombre: el contrato solo guardaría uno")
    void nombresDeEsquemaUnicos() throws Exception {
        Map<String, Set<String>> byName = new TreeMap<>();
        var scanner = new ClassPathScanningCandidateComponentProvider(false) {
            @Override
            protected boolean isCandidateComponent(AnnotatedBeanDefinition definition) {
                return definition.getMetadata().isConcrete();
            }
        };
        scanner.addIncludeFilter(new RegexPatternTypeFilter(Pattern.compile(".*\\.web\\.dto\\..+")));
        for (var candidate : scanner.findCandidateComponents("com.gresk")) {
            Class<?> type = Class.forName(candidate.getBeanClassName());
            if (!type.isRecord()) continue;
            Schema schema = type.getAnnotation(Schema.class);
            String name = schema == null || schema.name().isBlank() ? type.getSimpleName() : schema.name();
            byName.computeIfAbsent(name, key -> new TreeSet<>()).add(type.getName());
        }

        assertThat(byName).hasSizeGreaterThan(200);
        assertThat(byName.values()).allSatisfy(types -> assertThat(types).hasSize(1));
    }

    private JsonNode api(String group) throws Exception {
        return json.readTree(mvc.perform(get("/v3/api-docs" + group)).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
    }

    private interface OperationCheck {
        void accept(String name, JsonNode operation);
    }

    private static void forEachOperation(JsonNode api, OperationCheck check) {
        api.path("paths").fields().forEachRemaining(path -> {
            if (!path.getKey().startsWith("/api/")) return;
            path.getValue().fields().forEachRemaining(operation -> {
                if (METHODS.contains(operation.getKey())) check.accept(operation.getKey() + " " + path.getKey(), operation.getValue());
            });
        });
    }
}
