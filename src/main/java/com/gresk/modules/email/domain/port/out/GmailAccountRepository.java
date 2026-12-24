package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Optional;

public interface GmailAccountRepository {
    GmailAccount           save(GmailAccount token);
    Optional<GmailAccount> findByPromoterId(PromoterId promoterId);
    Optional<GmailAccount> findByGmailAddress(String gmailAddress);
    void                         deleteByPromoterId(PromoterId promoterId);
}
