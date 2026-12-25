package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.application.query.ListAccountsQuery;
import com.gresk.modules.account.domain.exception.AccountNotFoundException;
import com.gresk.modules.account.domain.model.Account;
import com.gresk.modules.account.domain.model.AccountSummary;
import com.gresk.modules.account.domain.model.RefreshToken;
import com.gresk.modules.account.domain.port.out.AccountDirectoryPort;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountAdministrationServicesTest {

    private static final PageQuery PAGE = new PageQuery(0, 20);

    private final InMemoryAccounts accounts = new InMemoryAccounts();
    private final InMemoryRefreshTokens tokens = new InMemoryRefreshTokens();
    private final ActivateAccountService activate = new ActivateAccountService(accounts);
    private final SuspendAccountService suspend = new SuspendAccountService(accounts, tokens);
    private final AccountQueryService api = new AccountQueryService(accounts);

    @Test
    void aprobarDejaLaCuentaActivaParaLosDemasModulos() {
        UUID id = accounts.given("sala@example.com", "x", AccountStatus.PENDING).getId().value();

        activate.execute(id);

        assertThat(api.statusOf(id)).isEqualTo(AccountStatus.ACTIVE);
    }

    @Test
    void suspenderCierraTodasSusSesiones() {
        Account account = accounts.given("fan@example.com", "x", AccountStatus.ACTIVE);
        tokens.save(RefreshToken.open(account.getId(), "Firefox", Instant.now(), Duration.ofDays(1)).token());

        suspend.execute(account.getId().value());

        assertThat(api.statusOf(account.getId().value())).isEqualTo(AccountStatus.SUSPENDED);
        assertThat(tokens.open(account.getId())).isZero();
    }

    @Test
    void unaCuentaQueNoExisteNoSeEncuentra() {
        UUID id = UUID.randomUUID();
        assertThatThrownBy(() -> activate.execute(id)).isInstanceOf(AccountNotFoundException.class);
        assertThatThrownBy(() -> suspend.execute(id)).isInstanceOf(AccountNotFoundException.class);
        assertThatThrownBy(() -> api.statusOf(id)).isInstanceOf(AccountNotFoundException.class);
    }

    @Test
    void elEmailEstaLibreHastaQueAlguienSeRegistra() {
        CheckEmailService checkEmail = new CheckEmailService(accounts);

        assertThat(checkEmail.isAvailable("Fan@example.com")).isTrue();
        accounts.given("fan@example.com", "x", AccountStatus.ACTIVE);
        assertThat(checkEmail.isAvailable("Fan@example.com")).isFalse();
    }

    @Test
    void losFiltrosEnBlancoNoFiltranYUnEstadoInventadoSeRechaza() {
        List<String> asked = new ArrayList<>();
        ListAccountsForAdminService list = new ListAccountsForAdminService(new AccountDirectoryPort() {
            @Override
            public PageResult<AccountSummary> findUsers(AccountStatus status, String city, PageQuery page) {
                asked.add("users " + status + " " + city);
                return new PageResult<>(List.of(), page, 0);
            }

            @Override
            public PageResult<AccountSummary> findPromoters(AccountStatus status, String city, PageQuery page) {
                asked.add("promoters " + status + " " + city);
                return new PageResult<>(List.of(), page, 0);
            }
        });

        list.users(new ListAccountsQuery(" ", "", PAGE));
        list.promoters(new ListAccountsQuery(" Girona ", "pending", PAGE));

        assertThat(asked).containsExactly("users null null", "promoters PENDING Girona");
        assertThatThrownBy(() -> list.users(new ListAccountsQuery(null, "RARO", PAGE)))
                .isInstanceOfSatisfying(ValidationException.class, e -> assertThat(e.getCode()).isEqualTo("INVALID_ACCOUNT_STATUS"));
    }
}
