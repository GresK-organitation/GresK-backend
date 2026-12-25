package com.gresk.modules.account.domain;

import com.gresk.modules.account.domain.exception.WeakPasswordException;
import com.gresk.modules.account.domain.service.PasswordPolicy;
import com.gresk.modules.account.infrastructure.config.AccountModuleConfig;
import com.gresk.shared.domain.valueobject.Email;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Con la lista de contraseñas comunes de verdad. */
class PasswordPolicyTest {

    private static final Email EMAIL = Email.of("laura.sala@example.com");

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "corta123,            PASSWORD_TOO_SHORT",
            "1234567890,          PASSWORD_TOO_COMMON",
            "P4ssw0rd2026!,       PASSWORD_TOO_COMMON",
            "Barcelona2026,       PASSWORD_TOO_COMMON",
            "2026Contraseña,      PASSWORD_TOO_COMMON",
            "aaaaaaaaaaaa,        PASSWORD_TOO_COMMON",
            "qwertyuiop,          PASSWORD_TOO_COMMON",
            "laura.sala99,        PASSWORD_TOO_COMMON",
    })
    void rechazaLasFlojasConSuMotivo(String password, String code) {
        withPolicy(policy -> assertThatThrownBy(() -> policy.check(password, EMAIL))
                .isInstanceOfSatisfying(WeakPasswordException.class, e -> assertThat(e.getCode()).isEqualTo(code)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"noches de sala pequeña", "tambor-lluvia-83", "xK9vTq2mPz"})
    void aceptaLasDemasSinPedirSimbolos(String password) {
        withPolicy(policy -> policy.check(password, EMAIL));
    }

    @ParameterizedTest
    @ValueSource(ints = {73, 200})
    void noAceptaMasDeLoQueBCryptTieneEnCuenta(int length) {
        withPolicy(policy -> assertThatThrownBy(() -> policy.check("abcdefg".repeat(40).substring(0, length), EMAIL))
                .isInstanceOfSatisfying(WeakPasswordException.class, e -> assertThat(e.getCode()).isEqualTo("PASSWORD_TOO_LONG")));
    }

    private static void withPolicy(java.util.function.Consumer<PasswordPolicy> test) {
        new ApplicationContextRunner().withUserConfiguration(AccountModuleConfig.class)
                .run(context -> test.accept(context.getBean(PasswordPolicy.class)));
    }
}
