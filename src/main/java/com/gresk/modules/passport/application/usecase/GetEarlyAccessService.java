package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.passport.application.dto.EarlyAccessDetails;
import com.gresk.modules.passport.application.port.in.GetEarlyAccessUseCase;
import com.gresk.modules.passport.domain.port.out.EarlyAccessRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetEarlyAccessService implements GetEarlyAccessUseCase {

    private final EarlyAccessRepository earlyAccess;

    @Override
    public Optional<EarlyAccessDetails> execute(UUID eventId, UUID viewerId) {
        return earlyAccess.findConfig(eventId).map(config -> new EarlyAccessDetails(config,
                (int) Math.max(0, config.quota() - earlyAccess.countRedemptions(eventId)),
                viewerId != null && earlyAccess.hasRedeemed(viewerId, eventId)));
    }
}
