package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.GetGmailAccountUseCase;
import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.port.out.GmailAccountRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class GetGmailAccountService implements GetGmailAccountUseCase {

    private final GmailAccountRepository accounts;

    @Override
    public Optional<GmailAccount> execute(UUID promoterId) {
        return accounts.findByPromoterId(PromoterId.of(promoterId));
    }
}
