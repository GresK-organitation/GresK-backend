package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.domain.port.out.UserPrivacyRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SetAccountPrivacyService {

    private final UserPrivacyRepository userPrivacyRepository;

    public void execute(UserId userId, boolean isPrivate) {
        userPrivacyRepository.setPrivate(userId, isPrivate);
    }
}
