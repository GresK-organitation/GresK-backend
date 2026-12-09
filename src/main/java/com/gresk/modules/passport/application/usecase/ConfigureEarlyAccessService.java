package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.passport.application.command.ConfigureEarlyAccessCommand;
import com.gresk.modules.passport.domain.exception.EarlyAccessNotOwnedException;
import com.gresk.modules.passport.domain.model.EarlyAccessConfig;
import com.gresk.modules.passport.domain.model.valueobject.LoyaltyLevel;
import com.gresk.modules.passport.domain.port.out.EarlyAccessConfigRepositoryPort;
import com.gresk.modules.passport.domain.port.out.EventStampInfoPort;
import com.gresk.modules.passport.domain.port.out.EventStampInfoPort.EventStampInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ConfigureEarlyAccessService {

    private final EarlyAccessConfigRepositoryPort configRepository;
    private final EventStampInfoPort eventStampInfoPort;

    public void handle(ConfigureEarlyAccessCommand command) {
        EventStampInfo info = eventStampInfoPort.fetch(command.eventId());
        if (!info.promoterId().equals(command.promoterId())) {
            throw new EarlyAccessNotOwnedException("El evento " + command.eventId() + " no pertenece a este promotor");
        }

        EarlyAccessConfig config = EarlyAccessConfig.configure(
                command.eventId(), command.enabled(), LoyaltyLevel.valueOf(command.minLevel()), command.quota());
        configRepository.save(config);
    }
}
