package com.gresk.modules.account.infrastructure.config;

import com.gresk.modules.account.domain.port.out.PasswordHasherPort;
import com.gresk.modules.account.infrastructure.persistence.entity.AccountEntity;
import com.gresk.modules.account.infrastructure.persistence.repository.AccountJpaRepository;
import com.gresk.shared.domain.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.assertArg;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminAccountSeederTest {

    private final AccountJpaRepository accounts = mock(AccountJpaRepository.class);
    private final PasswordHasherPort   hasher   = mock(PasswordHasherPort.class);

    /** `.env.example` trae las dos variables vacías: eso no es querer un administrador sin email. */
    @ParameterizedTest
    @CsvSource(value = {"'',''", "admin@gresk.test,''", "'',una-clave", "NULL,NULL"}, nullValues = "NULL")
    void sinEmailOSinClave_noCreaNada(String email, String password) {
        seeder(email, password).seed();
        verify(accounts, never()).save(any());
    }

    @Test
    void conLasDos_creaUnAdministrador() {
        when(hasher.hash("una-clave")).thenReturn("hash");
        seeder("admin@gresk.test", "una-clave").seed();
        verify(accounts).save(assertArg((AccountEntity admin) -> {
            assertThat(admin.getEmail()).isEqualTo("admin@gresk.test");
            assertThat(admin.getRoles()).containsExactly(Role.ADMIN);
        }));
    }

    @Test
    void siYaHayUno_noCreaOtro() {
        when(accounts.existsByRolesContaining(Role.ADMIN)).thenReturn(true);
        seeder("admin@gresk.test", "una-clave").seed();
        verify(accounts, never()).save(any());
    }

    private AdminAccountSeeder seeder(String email, String password) {
        AdminAccountSeeder seeder = new AdminAccountSeeder(accounts, hasher);
        ReflectionTestUtils.setField(seeder, "adminEmail", email);
        ReflectionTestUtils.setField(seeder, "adminPassword", password);
        return seeder;
    }
}
