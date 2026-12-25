package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.StartGmailConnectionUseCase;
import com.gresk.modules.email.domain.port.out.GmailAuthorizationPort;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class StartGmailConnectionService implements StartGmailConnectionUseCase {

    private final GmailOAuthStates states;
    private final GmailAuthorizationPort authorization;

    @Override
    public String execute(UUID promoterId) {
        return authorization.authorizationUrl(states.issue(PromoterId.of(promoterId)));
    }
}
