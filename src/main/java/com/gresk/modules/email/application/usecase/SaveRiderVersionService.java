package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.command.SaveRiderVersionCommand;
import com.gresk.modules.email.application.port.in.SaveRiderVersionUseCase;
import com.gresk.modules.email.domain.model.EmailRiderVersion;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
class SaveRiderVersionService implements SaveRiderVersionUseCase {

    private final RiderVersions versions;

    @Override
    public EmailRiderVersion execute(SaveRiderVersionCommand command) {
        versions.requireOwnEvent(command.eventId(), command.promoterId());
        return versions.append(command.eventId(), PromoterId.of(command.promoterId()),
                previous -> EmailRiderVersion.writtenByPromoter(command.eventId(), previous, command.riderData(), command.notes()));
    }
}
