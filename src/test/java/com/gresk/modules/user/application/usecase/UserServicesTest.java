package com.gresk.modules.user.application.usecase;

import com.gresk.modules.user.application.command.RegisterUserCommand;
import com.gresk.modules.user.application.command.UpdateUserProfileCommand;
import com.gresk.modules.user.application.dto.UserDashboard;
import com.gresk.modules.user.domain.exception.UserNotFoundException;
import com.gresk.modules.user.domain.model.EventRecommendation;
import com.gresk.modules.user.domain.model.MusicRecommendation;
import com.gresk.modules.user.domain.model.Track;
import com.gresk.modules.user.domain.model.User;
import com.gresk.modules.user.domain.model.UserTier;
import com.gresk.modules.user.domain.port.out.ShownArtistsPort;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.shared.domain.id.UserId;
import com.gresk.support.FakeImageStorage;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserServicesTest {

    private static final FileUpload IMAGE = new FileUpload("foto.png", "image/png", new byte[]{1});

    private final InMemoryUsers users = new InMemoryUsers();
    private final FakeImageStorage images = new FakeImageStorage();
    private final UserApiService api = new UserApiService(users);
    private final UpdateUserAvatarService updateAvatar =
            new UpdateUserAvatarService(users, images, TransactionOperations.withoutTransaction());

    @Test
    void registrarCreaElPerfilConElIdDeLaCuenta() {
        UUID account = UUID.randomUUID();

        new RegisterUserService(users).execute(new RegisterUserCommand(account, "fan@example.com", "Laura", null, "Girona", Set.of("ROCK"), "foto"));

        assertThat(api.get(account)).satisfies(view -> {
            assertThat(view.name()).isEqualTo("Laura");
            assertThat(view.city()).isEqualTo("Girona");
            assertThat(view.avatarAssetId()).isEqualTo("foto");
            assertThat(view.genres()).containsExactly(MusicGenre.ROCK);
        });
    }

    @Test
    void registrarSinGenerosValeYConUnoInventadoNo() {
        RegisterUserService register = new RegisterUserService(users);
        UUID account = UUID.randomUUID();
        register.execute(new RegisterUserCommand(account, "fan@example.com", "Laura", null, "Girona", null, null));

        assertThat(api.get(account).genres()).isEmpty();
        assertThatThrownBy(() -> register.execute(
                new RegisterUserCommand(UUID.randomUUID(), "otro@example.com", "Laura", null, "Girona", Set.of("RUIDO"), null)))
                .isInstanceOfSatisfying(ValidationException.class, e -> assertThat(e.getCode()).isEqualTo("INVALID_GENRE"));
    }

    @Test
    void editarElPerfil() {
        UUID id = users.given("Laura").getId().value();
        UpdateUserProfileService update = new UpdateUserProfileService(users);
        UpdateUserProfileCommand command = new UpdateUserProfileCommand("Marta", "Hola", "Girona", Set.of("JAZZ"));

        update.execute(id, command);

        assertThat(api.get(id).name()).isEqualTo("Marta");
        assertThat(api.get(id).genres()).containsExactly(MusicGenre.JAZZ);
        assertThatThrownBy(() -> update.execute(UUID.randomUUID(), command)).isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void cambiarLaFoto() {
        User user = users.given("Laura");

        updateAvatar.execute(user.getId().value(), IMAGE);

        assertThat(user.getAvatarAssetId().value()).isEqualTo("users/avatars/1");
    }

    @Test
    void siElPerfilNoExisteONoSeGuardaNoQuedaLaFoto() {
        User user = users.given("Laura");
        users.saveFailure = new IllegalStateException("base de datos");

        assertThatThrownBy(() -> updateAvatar.execute(user.getId().value(), IMAGE)).isSameAs(users.saveFailure);
        assertThat(images.uploads()).isEqualTo(1);
        assertThat(images.stored()).isEmpty();

        assertThatThrownBy(() -> updateAvatar.execute(UUID.randomUUID(), IMAGE)).isInstanceOf(UserNotFoundException.class);
        assertThat(images.uploads()).isEqualTo(1);
    }

    @Test
    void losDemasModulosSumanPuntosYConsultanPerfiles() {
        UUID id = users.given("Laura").getId().value();
        UUID unknown = UUID.randomUUID();

        api.addPoints(id, 500);

        assertThat(users.findById(UserId.of(id))).hasValueSatisfying(user -> assertThat(user.getTier()).isEqualTo(UserTier.PREMIUM));
        assertThat(api.exists(id)).isTrue();
        assertThat(api.exists(unknown)).isFalse();
        assertThat(api.find(id)).isPresent();
        assertThat(api.find(unknown)).isEmpty();
        assertThat(api.findAll(List.of(id, unknown))).hasSize(1);
        assertThat(api.search("Lau", new PageQuery(0, 10))).hasSize(1);
        assertThatThrownBy(() -> api.get(unknown)).isInstanceOf(UserNotFoundException.class);
        assertThatThrownBy(() -> api.addPoints(unknown, 10)).isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void elPanelJuntaPerfilConciertosYMusicaConUnaImagenPorDefecto() {
        UUID id = users.given("Laura").getId().value();
        EventRecommendation event = new EventRecommendation(UUID.randomUUID(), "Concierto", "Sala", Instant.now(), "img", "", BigDecimal.TEN);
        MusicRecommender music = new MusicRecommender((query, limit) -> List.of(new Track("Canción", "Grupo", "url", null, 10)),
                (genres, city) -> List.of(), new ShownArtistsPort() {
                    @Override
                    public Set<String> getShownIds(UUID userId) {
                        return Set.of();
                    }

                    @Override
                    public void markShown(UUID userId, Set<String> spotifyArtistIds) {}
                });
        GetUserDashboardService service = new GetUserDashboardService(users, (city, genres) -> List.of(event), music,
                asset -> asset == null || asset.isEmpty() ? "default" : asset.value());

        UserDashboard dashboard = service.execute(id);

        assertThat(dashboard.name()).isEqualTo("Laura");
        assertThat(dashboard.avatarUrl()).isEqualTo("default");
        assertThat(dashboard.events()).singleElement().satisfies(e -> assertThat(e.category()).isEqualTo("General"));
        assertThat(dashboard.music()).isNotEmpty().extracting(MusicRecommendation::imageUrl).containsOnly("default");
        assertThatThrownBy(() -> service.execute(UUID.randomUUID())).isInstanceOf(UserNotFoundException.class);
    }
}
