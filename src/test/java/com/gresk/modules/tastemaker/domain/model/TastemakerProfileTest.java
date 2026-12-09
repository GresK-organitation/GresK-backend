package com.gresk.modules.tastemaker.domain.model;

import com.gresk.modules.account.domain.model.AccountId;
import com.gresk.modules.tastemaker.domain.exception.InvalidTastemakerException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TastemakerProfileTest {

    private final AccountId accountId = AccountId.of(UUID.randomUUID());

    @Test
    void inviteCreaUnPerfilYaVerificado() {
        TastemakerProfile profile = TastemakerProfile.invite(accountId, TastemakerType.PROMOTER, "Sala X", null);

        assertEquals(TastemakerStatus.VERIFIED, profile.getStatus());
        assertTrue(profile.isActive());
    }

    @Test
    void rechazaNombreVacio() {
        assertThrows(InvalidTastemakerException.class, () ->
                TastemakerProfile.invite(accountId, TastemakerType.LABEL, "  ", null));
    }

    @Test
    void revokeDesactivaElPerfil() {
        TastemakerProfile profile = TastemakerProfile.invite(accountId, TastemakerType.JOURNALIST, "Crítica X", null);

        profile.revoke();

        assertEquals(TastemakerStatus.REVOKED, profile.getStatus());
        assertTrue(!profile.isActive());
    }

    @Test
    void revokeDosVecesLanzaExcepcion() {
        TastemakerProfile profile = TastemakerProfile.invite(accountId, TastemakerType.JOURNALIST, "Crítica X", null);
        profile.revoke();

        assertThrows(InvalidTastemakerException.class, profile::revoke);
    }

    @Test
    void reinstateSoloFuncionaSobreUnPerfilRevocado() {
        TastemakerProfile profile = TastemakerProfile.invite(accountId, TastemakerType.MEDIA_OUTLET, "Medio X", null);

        assertThrows(InvalidTastemakerException.class, profile::reinstate);

        profile.revoke();
        profile.reinstate();
        assertEquals(TastemakerStatus.VERIFIED, profile.getStatus());
    }
}
