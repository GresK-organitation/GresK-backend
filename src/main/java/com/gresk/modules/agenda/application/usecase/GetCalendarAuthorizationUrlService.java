package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.port.in.GetCalendarAuthorizationUrlUseCase;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.port.out.ExternalCalendarPort;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetCalendarAuthorizationUrlService implements GetCalendarAuthorizationUrlUseCase {

    private final CalendarOAuthStates states;
    private final CalendarProviders providers;

    @Override
    public String execute(UUID promoterId, CalendarProvider provider) {
        ExternalCalendarPort calendar = providers.get(provider);
        return calendar.authorizationUrl(states.issue(PromoterId.of(promoterId), provider));
    }
}
