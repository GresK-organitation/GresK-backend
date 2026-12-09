package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.account.domain.model.AccountId;
import com.gresk.modules.tastemaker.domain.exception.TastemakerNotFoundException;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetMyTastemakerProfileUseCase {

    private final TastemakerRepository tastemakerRepository;

    @Transactional(readOnly = true)
    public TastemakerProfile execute(String accountId) {
        return tastemakerRepository.findByAccountId(AccountId.of(UUID.fromString(accountId)))
                .orElseThrow(() -> new TastemakerNotFoundException("No hay perfil de tastemaker para esta cuenta"));
    }
}
