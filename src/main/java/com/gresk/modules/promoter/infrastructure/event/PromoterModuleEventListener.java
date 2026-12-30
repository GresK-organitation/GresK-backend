package com.gresk.modules.promoter.infrastructure.event;

import com.gresk.modules.account.api.event.PromoterRegisteredEvent;
import com.gresk.modules.promoter.application.command.RegisterPromoterCommand;
import com.gresk.modules.promoter.application.port.in.RegisterPromoterUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Crea el perfil en la misma transacción que la cuenta: si falla, no queda una cuenta sin perfil. */
@Component
@RequiredArgsConstructor
public class PromoterModuleEventListener {

    private final RegisterPromoterUseCase registerPromoter;

    @EventListener
    public void on(PromoterRegisteredEvent event) {
        registerPromoter.execute(new RegisterPromoterCommand(event.accountId(), event.email(), event.companyName(), event.street(),
                event.city(), event.country(), event.description(), event.musicalGenres(), event.logoAssetId(), event.phone(),
                event.website()));
    }
}
