package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.api.event.PromoterRegisteredEvent;
import com.gresk.modules.account.api.event.UserRegisteredEvent;
import com.gresk.modules.account.application.command.RegisterPromoterAccountCommand;
import com.gresk.modules.account.application.command.RegisterUserAccountCommand;
import com.gresk.modules.account.domain.exception.AccountAlreadyExistsException;
import com.gresk.modules.account.domain.exception.WeakPasswordException;
import com.gresk.modules.account.domain.service.PasswordPolicy;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.support.FakeImageStorage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegisterAccountServicesTest {

    private static final FileUpload IMAGE = new FileUpload("foto.png", "image/png", new byte[]{1});
    private static final String PASSWORD = "noches de sala pequeña";

    private final InMemoryAccounts accounts = new InMemoryAccounts();
    private final FakeImageStorage images = new FakeImageStorage();
    private final List<Object> events = new ArrayList<>();
    private RuntimeException profileFailure;

    private final AccountRegistrar registrar = new AccountRegistrar(accounts, new FakePasswordHasher(), new PasswordPolicy(List.of("password")),
            images, event -> {
                if (profileFailure != null) throw profileFailure;
                events.add(event);
            }, TransactionOperations.withoutTransaction());
    private final RegisterUserAccountService registerFan = new RegisterUserAccountService(registrar);
    private final RegisterPromoterAccountService registerPromoter = new RegisterPromoterAccountService(registrar);

    @Test
    void elFanSeGuardaYSuPerfilSePideConElAvatarYaSubido() {
        AccountId id = registerFan.execute(fan(PASSWORD, IMAGE));

        assertThat(accounts.findById(id)).hasValueSatisfying(account -> {
            assertThat(account.getStatus()).isEqualTo(AccountStatus.ACTIVE);
            assertThat(account.getPasswordHash()).isEqualTo("hash:" + PASSWORD);
        });
        assertThat(events).containsExactly(new UserRegisteredEvent(
                id.value(), "fan@example.com", "Laura", "Hola", "Barcelona", Set.of("ROCK"), "users/avatars/1"));
    }

    @Test
    void laPromotoraQuedaPendienteConTodosSusDatos() {
        AccountId id = registerPromoter.execute(RegisterPromoterAccountCommand.builder()
                .email("info@example.com").rawPassword(PASSWORD).companyName("Sala").street("Carrer Nou 1").city("Barcelona")
                .country("España").description("Hola").musicalGenres(Set.of("INDIE")).phone("600").website("https://sala.example")
                .logo(IMAGE).build());

        assertThat(accounts.findById(id)).hasValueSatisfying(account -> assertThat(account.getStatus()).isEqualTo(AccountStatus.PENDING));
        assertThat(events).containsExactly(new PromoterRegisteredEvent(id.value(), "info@example.com", "Sala", "Hola",
                "Carrer Nou 1", "Barcelona", "España", Set.of("INDIE"), "promoters/logos/1", "600", "https://sala.example"));
    }

    @Test
    void sinImagenOConUnaVaciaNoSeSubeNada() {
        registerFan.execute(fan(PASSWORD, null));

        assertThat(images.uploads()).isZero();
        assertThat(events).singleElement().isInstanceOfSatisfying(UserRegisteredEvent.class,
                event -> assertThat(event.avatarAssetId()).isEmpty());
    }

    @Test
    void unEmailRepetidoOUnaContrasenaFlojaNoLleganASubirLaImagen() {
        assertThatThrownBy(() -> registerFan.execute(fan("corta", IMAGE))).isInstanceOf(WeakPasswordException.class);
        accounts.given("fan@example.com", "hash:x", AccountStatus.ACTIVE);
        assertThatThrownBy(() -> registerFan.execute(fan(PASSWORD, IMAGE))).isInstanceOf(AccountAlreadyExistsException.class);

        assertThat(images.uploads()).isZero();
        assertThat(accounts.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Si el perfil falla se borra la imagen y llega el error original")
    void compensacion() {
        profileFailure = new IllegalStateException("perfil");

        assertThatThrownBy(() -> registerFan.execute(fan(PASSWORD, IMAGE))).isSameAs(profileFailure);

        assertThat(images.uploads()).isEqualTo(1);
        assertThat(images.stored()).isEmpty();
    }

    @Test
    void siTampocoSePuedeBorrarLaImagenMandaElErrorOriginal() {
        profileFailure = new IllegalStateException("perfil");
        RuntimeException deleteFailure = new IllegalStateException("borrado");
        images.failOnDelete(deleteFailure);

        assertThatThrownBy(() -> registerFan.execute(fan(PASSWORD, IMAGE))).isSameAs(profileFailure).hasSuppressedException(deleteFailure);
    }

    private static RegisterUserAccountCommand fan(String password, FileUpload avatar) {
        return RegisterUserAccountCommand.builder().email("Fan@Example.com").rawPassword(password).name("Laura").description("Hola")
                .city("Barcelona").musicGenres(Set.of("ROCK")).avatar(avatar).build();
    }
}
