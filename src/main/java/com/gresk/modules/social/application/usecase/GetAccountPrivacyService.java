package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.application.port.in.GetAccountPrivacyUseCase;
import com.gresk.modules.social.domain.port.out.UserPrivacyRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetAccountPrivacyService implements GetAccountPrivacyUseCase {

    private final UserPrivacyRepository privacy;

    @Override
    public boolean isPrivate(UUID userId) {
        return privacy.isPrivate(UserId.of(userId));
    }
}
