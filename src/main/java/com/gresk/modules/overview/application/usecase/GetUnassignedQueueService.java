package com.gresk.modules.overview.application.usecase;

import com.gresk.modules.contract.api.ContractDirectoryApi;
import com.gresk.modules.email.api.EmailDirectoryApi;
import com.gresk.modules.overview.application.port.in.GetUnassignedQueueUseCase;
import com.gresk.modules.overview.domain.model.UnassignedQueue;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetUnassignedQueueService implements GetUnassignedQueueUseCase {

    private static final int LIMIT = 100;

    private final EmailDirectoryApi emails;
    private final ContractDirectoryApi contracts;

    @Override
    public UnassignedQueue execute(UUID promoterId) {
        return new UnassignedQueue(emails.findUnassigned(promoterId, LIMIT), contracts.findUnassigned(promoterId, LIMIT),
                emails.countUnassigned(promoterId), contracts.countUnassigned(promoterId));
    }
}
