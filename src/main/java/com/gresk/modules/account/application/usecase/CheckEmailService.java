package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.application.port.in.CheckEmailUseCase;
import com.gresk.modules.account.domain.port.out.AccountRepository;
import com.gresk.shared.domain.valueobject.Email;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CheckEmailService implements CheckEmailUseCase {

    private final AccountRepository accounts;

    @Override
    public boolean isAvailable(String email) {
        return !accounts.existsByEmail(Email.of(email));
    }
}
