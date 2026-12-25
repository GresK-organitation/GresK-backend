package com.gresk.modules.user.infrastructure.event;

import com.gresk.modules.account.api.event.UserRegisteredEvent;
import com.gresk.modules.user.application.command.RegisterUserCommand;
import com.gresk.modules.user.application.port.in.RegisterUserUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserModuleEventListener {

    private final RegisterUserUseCase registerUserUseCase;

    @EventListener
    public void on(UserRegisteredEvent event) {
        registerUserUseCase.execute(RegisterUserCommand.builder()
                .accountId(event.accountId())
                .email(event.email())
                .name(event.name())
                .description(event.description())
                .city(event.city())
                .musicGenres(event.musicGenres())
                .avatarAssetId(event.avatarAssetId())
                .build()
        );
    }
}
