package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.GetRiderVersionUseCase;
import com.gresk.modules.email.domain.model.EmailRiderVersion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class GetRiderVersionService implements GetRiderVersionUseCase {

    private final RiderVersions versions;

    @Override
    public EmailRiderVersion execute(UUID eventId, UUID versionId, UUID promoterId) {
        return versions.find(eventId, versionId, promoterId);
    }
}
