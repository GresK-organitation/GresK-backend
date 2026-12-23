package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.passport.application.command.ConfigureEarlyAccessCommand;
import com.gresk.modules.passport.application.port.in.ConfigureEarlyAccessUseCase;
import com.gresk.modules.passport.domain.exception.EarlyAccessNotOwnedException;
import com.gresk.modules.passport.domain.model.EarlyAccessConfig;
import com.gresk.modules.passport.domain.port.out.EarlyAccessRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ConfigureEarlyAccessService implements ConfigureEarlyAccessUseCase {

    private final EarlyAccessRepository earlyAccess;
    private final EventApi events;

    @Override
    public void execute(ConfigureEarlyAccessCommand command) {
        if (!command.promoterId().equals(events.get(command.eventId()).promoterId())) throw new EarlyAccessNotOwnedException();
        earlyAccess.save(new EarlyAccessConfig(command.eventId(), command.enabled(), command.minLevel(), command.quota()));
    }
}
