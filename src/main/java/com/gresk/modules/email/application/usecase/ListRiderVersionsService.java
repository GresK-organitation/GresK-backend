package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.ListRiderVersionsUseCase;
import com.gresk.modules.email.domain.model.EmailRiderVersion;
import com.gresk.modules.email.domain.port.out.EmailRiderVersionRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ListRiderVersionsService implements ListRiderVersionsUseCase {

    private final RiderVersions versions;
    private final EmailRiderVersionRepository riders;

    @Override
    public PageResult<EmailRiderVersion> execute(UUID eventId, UUID promoterId, PageQuery page) {
        versions.requireOwnEvent(eventId, promoterId);
        return riders.findPage(eventId, page);
    }
}
