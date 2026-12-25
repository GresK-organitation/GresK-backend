package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.Optional;

public interface GmailAccountRepository {

    GmailAccount save(GmailAccount account);

    Optional<GmailAccount> findByPromoterId(PromoterId promoterId);

    /** Bloquea la cuenta hasta el final de la transacción. */
    Optional<GmailAccount> findByPromoterIdForUpdate(PromoterId promoterId);

    /** Dos promotoras pueden compartir buzón. */
    List<GmailAccount> findByAddress(String gmailAddress);

    /** Las que se pueden sincronizar. */
    List<GmailAccount> findActive();

    void delete(PromoterId promoterId);
}
