package com.gresk.modules.tastemaker.domain.model;

import com.gresk.modules.tastemaker.domain.exception.InvalidTastemakerException;
import com.gresk.shared.domain.id.AccountId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TastemakerProfileTest {

    private static final AccountId ACCOUNT = AccountId.of(UUID.randomUUID());

    @Test
    void naceVerificado() {
        TastemakerProfile tastemaker = TastemakerProfile.invite(ACCOUNT, TastemakerType.JOURNALIST, " Radio Uno ", " ");

        assertThat(tastemaker.isActive()).isTrue();
        assertThat(tastemaker.getDisplayName()).isEqualTo("Radio Uno");
        assertThat(tastemaker.getBio()).isNull();
        assertThat(tastemaker.getVerifiedAt()).isNotNull();
        assertThat(tastemaker.belongsTo(ACCOUNT)).isTrue();
        assertThat(tastemaker.belongsTo(AccountId.of(UUID.randomUUID()))).isFalse();
    }

    @Test
    void elNombreEsObligatorioYLosTextosTienenTope() {
        assertThatThrownBy(() -> invite(null, null)).isInstanceOf(InvalidTastemakerException.class);
        assertThatThrownBy(() -> invite(" ", null)).isInstanceOf(InvalidTastemakerException.class);
        assertThatThrownBy(() -> invite("a".repeat(151), null)).isInstanceOf(InvalidTastemakerException.class);
        assertThatThrownBy(() -> invite("Radio", "a".repeat(1001))).isInstanceOf(InvalidTastemakerException.class);
        assertThat(invite("Radio", "a".repeat(1000)).getBio()).hasSize(1000);
    }

    @Test
    void soloSeRevocaUnaVez() {
        TastemakerProfile tastemaker = invite("Radio", null);
        tastemaker.revoke();

        assertThat(tastemaker.isActive()).isFalse();
        assertThatThrownBy(tastemaker::revoke).isInstanceOf(InvalidTastemakerException.class);
    }

    private static TastemakerProfile invite(String name, String bio) {
        return TastemakerProfile.invite(ACCOUNT, TastemakerType.LABEL, name, bio);
    }
}
