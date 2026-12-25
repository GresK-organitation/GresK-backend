package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.application.command.LoginCommand;
import com.gresk.modules.account.application.dto.Session;
import com.gresk.modules.account.domain.exception.AccountNotAllowedException;
import com.gresk.modules.account.domain.exception.InvalidAccountCredentialsException;
import com.gresk.modules.account.domain.exception.InvalidRefreshTokenException;
import com.gresk.modules.account.domain.model.Account;
import com.gresk.modules.account.domain.model.AuthToken;
import com.gresk.shared.domain.AccountStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Entrar, renovar, salir y limpiar, con los puertos en memoria. */
class SessionServicesTest {

    private static final Duration TTL = Duration.ofDays(30);

    private final InMemoryAccounts accounts = new InMemoryAccounts();
    private final InMemoryRefreshTokens tokens = new InMemoryRefreshTokens();
    private final FakePasswordHasher hasher = new FakePasswordHasher();
    private final SessionIssuer issuer = new SessionIssuer((id, roles) -> new AuthToken("jwt-" + id.value(), 900), tokens, TTL);
    private final LoginService login = new LoginService(accounts, hasher, issuer);
    private final RefreshSessionService refresh = new RefreshSessionService(accounts, tokens, issuer);
    private final LogoutService logout = new LogoutService(accounts, tokens);

    @Test
    void entrarAbreUnaSesion() {
        Account account = accounts.given("fan@example.com", "hash:clave", AccountStatus.ACTIVE);

        Session session = login("fan@example.com", "clave");

        assertThat(session.accessToken().token()).isEqualTo("jwt-" + account.getId().value());
        assertThat(tokens.open(account.getId())).isEqualTo(1);
    }

    @Test
    @DisplayName("Con la contraseña mal responde igual exista o no la cuenta, y tarda lo mismo")
    void credencialesMalas() {
        accounts.given("fan@example.com", "hash:clave", AccountStatus.SUSPENDED);

        assertThatThrownBy(() -> login("fan@example.com", "otra")).isInstanceOf(InvalidAccountCredentialsException.class);
        assertThatThrownBy(() -> login("nadie@example.com", "otra")).isInstanceOf(InvalidAccountCredentialsException.class);
        assertThat(hasher.simulated).isEqualTo(1);
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({"PENDING, ACCOUNT_PENDING_APPROVAL", "SUSPENDED, ACCOUNT_SUSPENDED"})
    void quienAciertaLaContrasenaSabePorQueNoEntra(AccountStatus status, String code) {
        accounts.given("fan@example.com", "hash:clave", status);

        assertThatThrownBy(() -> login("fan@example.com", "clave"))
                .isInstanceOfSatisfying(AccountNotAllowedException.class, e -> assertThat(e.getCode()).isEqualTo(code));
    }

    @Test
    void unaCuentaBorradaNoSeDistingueDeUnaQueNoExiste() {
        accounts.given("fan@example.com", "hash:clave", AccountStatus.DELETED);

        assertThatThrownBy(() -> login("fan@example.com", "clave")).isInstanceOf(InvalidAccountCredentialsException.class);
    }

    @Test
    void unHashAntiguoSeRenuevaAlEntrar() {
        Account account = accounts.given("fan@example.com", "old:clave", AccountStatus.ACTIVE);

        login("fan@example.com", "clave");

        assertThat(accounts.findById(account.getId())).hasValueSatisfying(saved -> assertThat(saved.getPasswordHash()).isEqualTo("hash:clave"));
    }

    @Test
    void renovarCambiaElTokenYRepetirElViejoCierraLaSesion() {
        Account account = accounts.given("fan@example.com", "hash:clave", AccountStatus.ACTIVE);
        String first = login("fan@example.com", "clave").refreshToken();

        String second = refresh.execute(first, "Firefox").refreshToken();
        assertThat(second).isNotEqualTo(first);
        assertThat(tokens.open(account.getId())).isEqualTo(1);

        assertThatThrownBy(() -> refresh.execute(first, "Firefox")).isInstanceOf(InvalidRefreshTokenException.class);
        assertThat(tokens.open(account.getId())).isZero();
    }

    @Test
    void unaCuentaSuspendidaNoRenuevaYPierdeSusSesiones() {
        Account account = accounts.given("fan@example.com", "hash:clave", AccountStatus.ACTIVE);
        String token = login("fan@example.com", "clave").refreshToken();
        account.suspend();

        assertThatThrownBy(() -> refresh.execute(token, null)).isInstanceOf(InvalidRefreshTokenException.class);
        assertThat(tokens.open(account.getId())).isZero();
    }

    @Test
    void sinTokenConUnoInventadoOCaducadoNoHaySesion() {
        Account account = accounts.given("fan@example.com", "hash:clave", AccountStatus.ACTIVE);
        String expired = new SessionIssuer((id, roles) -> new AuthToken("jwt", 900), tokens, Duration.ofSeconds(-1))
                .open(account, null).refreshToken();

        for (String token : new String[]{null, " ", "inventado", expired}) {
            assertThatThrownBy(() -> refresh.execute(token, null)).isInstanceOf(InvalidRefreshTokenException.class);
        }
    }

    @Test
    void salirCierraEsaSesionYSalirDeTodoLasCierraTodas() {
        Account account = accounts.given("fan@example.com", "hash:clave", AccountStatus.ACTIVE);
        String phone = login("fan@example.com", "clave").refreshToken();
        login("fan@example.com", "clave");
        login("fan@example.com", "clave");

        logout.logout(phone);
        assertThat(tokens.open(account.getId())).isEqualTo(2);
        logout.logoutAll(account.getId().value());
        assertThat(tokens.open(account.getId())).isZero();
        assertThatCode(() -> logout.logout(null)).doesNotThrowAnyException();
    }

    @Test
    void sesion_noEnsenaSusTokensEnElLog() {
        assertThat(new Session(new AuthToken("acceso", 1000), "renovacion")).hasToString("Session[***]");
    }

    @Test
    void laLimpiezaSoloBorraLasCaducadas() {
        Account account = accounts.given("fan@example.com", "hash:clave", AccountStatus.ACTIVE);
        login("fan@example.com", "clave");
        PurgeExpiredSessionsService purge = new PurgeExpiredSessionsService(tokens);

        assertThat(purge.execute(Instant.now())).isZero();
        assertThat(purge.execute(Instant.now().plus(TTL).plusSeconds(1))).isEqualTo(1);
        assertThat(tokens.open(account.getId())).isZero();
    }

    private Session login(String email, String password) {
        return login.execute(new LoginCommand(email, password, "Firefox"));
    }
}
