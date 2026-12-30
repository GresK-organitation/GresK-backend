package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.ConfirmRiderVersionUseCase;
import com.gresk.modules.email.domain.model.EmailRiderVersion;
import com.gresk.modules.email.domain.port.out.EmailRiderVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
class ConfirmRiderVersionService implements ConfirmRiderVersionUseCase {

    private final RiderVersions versions;
    private final EmailRiderVersionRepository riders;

    @Override
    public EmailRiderVersion execute(UUID eventId, UUID versionId, UUID promoterId) {
        EmailRiderVersion version = versions.find(eventId, versionId, promoterId);
        version.confirm();
        return riders.save(version);
    }
}
