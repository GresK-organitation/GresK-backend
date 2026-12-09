package com.gresk.modules.artist.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Presencia en Explora: quién puede editarla y cómo afecta a la búsqueda de descubrimiento. */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class ArtistExploreProfileIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    private static final UUID PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111101");
    private static final UUID OTHER_PROMOTER = UUID.fromString("11111111-1111-1111-1111-111111111102");
    private static final UUID ARTIST = UUID.fromString("b0000000-0000-0000-0000-000000000001");
    private static final String NAME = "Zzz Explora Test";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private JdbcTemplate jdbc;

    @BeforeEach
    void setUp() {
        jdbc.update("DELETE FROM artists WHERE id = ?", ARTIST);
        jdbc.update("""
                INSERT INTO artists (id, promoter_id, name, origin, contact, spotify_artist_id)
                VALUES (?, ?, ?, 'Málaga, España', 'x@test.com', 'abc123')
                """, ARTIST, PROMOTER, NAME);
    }

    @Test
    @DisplayName("Sin perfil guardado, el artista aparece con ciudad y escucha derivadas")
    void visibleByDefault() throws Exception {
        JsonNode artist = search("name", NAME).get(0);

        assertThat(artist.get("city").asText()).isEqualTo("Málaga");
        assertThat(artist.get("spotifyUrl").asText()).isEqualTo("https://open.spotify.com/artist/abc123");
        assertThat(artist.get("styleTags")).isEmpty();
    }

    @Test
    @DisplayName("Las etiquetas salen en la búsqueda y la ciudad se filtra sin tildes")
    void tagsAndCityAreSearchable() throws Exception {
        save(PROMOTER, "{\"styleTags\":[\"copla electrónica\"],\"soundsLike\":[\"Califato\"]}", 200);

        JsonNode artist = search("name", "copla electr").get(0);
        assertThat(artist.get("name").asText()).isEqualTo(NAME);
        assertThat(artist.get("soundsLike").get(0).asText()).isEqualTo("Califato");
        assertThat(names(search("city", "malaga"))).contains(NAME);
    }

    @Test
    @DisplayName("Un artista oculto no aparece en Explora")
    void hiddenArtistIsNotListed() throws Exception {
        save(PROMOTER, "{\"visible\":false}", 200);

        assertThat(search("name", NAME)).isEmpty();
        assertThat(search("sort", "FEED")).noneMatch(a -> NAME.equals(a.get("name").asText()));
    }

    @Test
    @DisplayName("Otra promotora no puede cambiar el perfil y un exceso de etiquetas se rechaza")
    void ownershipAndValidation() throws Exception {
        save(OTHER_PROMOTER, "{\"visible\":false}", 404);
        save(PROMOTER, "{\"styleTags\":[\"a\",\"b\",\"c\",\"d\"]}", 422);

        assertThat(names(search("name", NAME))).containsExactly(NAME);
    }

    private JsonNode search(String param, String value) throws Exception {
        String body = mvc.perform(get("/api/v1/discovery/artists").param(param, value).param("size", "100")
                        .with(authentication(auth(PROMOTER, "ROLE_USER"))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        return objectMapper.readTree(body).get("content");
    }

    private static List<String> names(JsonNode artists) {
        List<String> names = new java.util.ArrayList<>();
        artists.forEach(a -> names.add(a.get("name").asText()));
        return names;
    }

    private void save(UUID promoter, String json, int expected) throws Exception {
        mvc.perform(put("/api/v1/artists/{id}/explore-profile", ARTIST)
                        .with(authentication(auth(promoter, "ROLE_PROMOTER")))
                        .contentType("application/json").characterEncoding("UTF-8").content(json))
                .andExpect(status().is(expected));
    }

    private static UsernamePasswordAuthenticationToken auth(UUID principalId, String role) {
        return new UsernamePasswordAuthenticationToken(
                principalId.toString(), null, List.of(new SimpleGrantedAuthority(role)));
    }
}
