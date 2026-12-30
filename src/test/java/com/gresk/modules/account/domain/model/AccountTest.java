package com.gresk.modules.account.domain.model;

import com.gresk.modules.account.domain.exception.AccountAlreadyActiveException;
import com.gresk.modules.account.domain.exception.AccountNotActiveException;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.Role;
import com.gresk.shared.domain.valueobject.Email;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountTest {

    private static final Email EMAIL = Email.of("sala@example.com");

    @Test
    void unFanEntraNadaMasRegistrarse() {
        Account fan = Account.registerFan(EMAIL, "hash");

        assertThat(fan.getStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(fan.getRoles()).containsExactly(Role.USER);
        assertThatThrownBy(fan::activate).isInstanceOf(AccountAlreadyActiveException.class);
    }

    @Test
    @DisplayName("Una promotora espera la aprobación, y no se puede suspender hasta entonces")
    void promotora() {
        Account promoter = Account.registerPromoter(EMAIL, "hash");

        assertThat(promoter.getStatus()).isEqualTo(AccountStatus.PENDING);
        assertThat(promoter.getRoles()).containsExactly(Role.PROMOTER);
        assertThatThrownBy(promoter::suspend).isInstanceOf(AccountNotActiveException.class);

        promoter.activate();
        assertThat(promoter.getStatus()).isEqualTo(AccountStatus.ACTIVE);
    }

    @Test
    void unaCuentaSuspendidaSePuedeReactivar() {
        Account fan = Account.registerFan(EMAIL, "hash");

        fan.suspend();
        assertThat(fan.getStatus()).isEqualTo(AccountStatus.SUSPENDED);
        assertThatThrownBy(fan::suspend).isInstanceOf(AccountNotActiveException.class);

        fan.activate();
        assertThat(fan.getStatus()).isEqualTo(AccountStatus.ACTIVE);
    }
}
