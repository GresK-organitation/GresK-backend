package com.gresk.modules.email.infrastructure.security;

import com.gresk.shared.infrastructure.security.TokenCipher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Los tokens de Gmail, con su propia clave. */
@Component
public class TokenEncryptionService extends TokenCipher {

    public TokenEncryptionService(@Value("${gresk.email.encryption.key:}") String base64Key) {
        super(base64Key, "gresk.email.encryption.key");
    }
}
