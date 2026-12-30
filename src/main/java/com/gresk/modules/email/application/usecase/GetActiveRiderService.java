package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.GetActiveRiderUseCase;
import com.gresk.modules.email.domain.model.EmailRiderVersion;
import com.gresk.modules.email.domain.port.out.EmailRiderVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class GetActiveRiderService implements GetActiveRiderUseCase {

    private final RiderVersions versions;
    private final EmailRiderVersionRepository riders;

    @Override
    public Optional<EmailRiderVersion> execute(UUID eventId, UUID promoterId) {
        versions.requireOwnEvent(eventId, promoterId);
        return riders.findActive(eventId);
    }
}
