package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.tastemaker.application.port.in.GetMyTastemakerProfileUseCase;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetMyTastemakerProfileService implements GetMyTastemakerProfileUseCase {

    private final TastemakerAccess access;

    @Override
    public TastemakerProfile execute(UUID accountId) {
        return access.ofAccount(accountId);
    }
}
