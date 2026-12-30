package com.gresk.modules.email.infrastructure.adapter.gmail;

import com.gresk.shared.infrastructure.security.TokenCipher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Los tokens de Gmail, con su propia clave. */
@Component
public class GmailTokenCipher extends TokenCipher {

    public GmailTokenCipher(@Value("${gresk.email.encryption.key:}") String base64Key) {
        super(base64Key, "gresk.email.encryption.key");
    }
}
