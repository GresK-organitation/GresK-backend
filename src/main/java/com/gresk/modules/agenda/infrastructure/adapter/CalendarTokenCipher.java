package com.gresk.modules.agenda.infrastructure.adapter;

import com.gresk.modules.agenda.domain.exception.CalendarAuthorizationLostException;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.model.valueobject.OAuthTokenRef;
import com.gresk.shared.infrastructure.security.TokenCipher;

import java.time.Instant;

/** Los tokens de calendario, con su propia clave. */
public class CalendarTokenCipher extends TokenCipher {

    public CalendarTokenCipher(String base64Key) {
        super(base64Key, "gresk.agenda.calendar-sync.encryption-key");
    }

    /** {@code previousRefresh} si el proveedor no ha mandado otro: quiere decir que el de antes sigue valiendo. */
    public OAuthTokenRef encrypt(OAuthTokenResponse response, String previousRefresh) {
        String refresh = response.refreshToken() == null ? previousRefresh : encrypt(response.refreshToken());
        return new OAuthTokenRef(encrypt(response.accessToken()), refresh,
                response.expiresIn() == null ? null : Instant.now().plusSeconds(response.expiresIn()));
    }

    public String bearer(OAuthTokenRef tokens, CalendarProvider provider) {
        return "Bearer " + open(tokens.accessTokenCiphertext(), provider);
    }

    public String refreshToken(OAuthTokenRef tokens, CalendarProvider provider) {
        return open(tokens.refreshTokenCiphertext(), provider);
    }

    /** Si la clave ha cambiado no se puede leer: la única salida es volver a conectar. */
    private String open(String encrypted, CalendarProvider provider) {
        try {
            return decrypt(encrypted);
        } catch (IllegalStateException e) {
            throw new CalendarAuthorizationLostException(provider);
        }
    }
}
