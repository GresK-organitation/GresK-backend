package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.application.port.in.SetAccountPrivacyUseCase;
import com.gresk.modules.social.domain.port.out.UserPrivacyRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SetAccountPrivacyService implements SetAccountPrivacyUseCase {

    private final UserPrivacyRepository privacy;

    @Override
    public void execute(UUID userId, boolean isPrivate) {
        privacy.setPrivate(UserId.of(userId), isPrivate);
    }
}
