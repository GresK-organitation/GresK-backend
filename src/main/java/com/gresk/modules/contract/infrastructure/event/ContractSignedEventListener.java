package com.gresk.modules.contract.infrastructure.event;

import com.gresk.modules.agenda.api.AgendaApi;
import com.gresk.modules.agenda.api.NewTask;
import com.gresk.modules.contract.domain.model.ContractType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class ContractSignedEventListener implements ApplicationListener<ContractSignedEvent> {

    private final AgendaApi agenda;

    @Override
    @Async
    public void onApplicationEvent(ContractSignedEvent event) {
        if (event.getContractType() != ContractType.PERFORMANCE) return;
        if (event.getLinkedEventId() == null) return;

        try {
            String description = "Contrato de actuación firmado con " + event.getPartyBName()
                    + (event.getFeeAmount() != null ? ". Caché: " + event.getFeeAmount() + " EUR" : "");

            agenda.addTask(new NewTask(event.getPromoterId().value(), "Contrato firmado: " + event.getReferenceNumber(), description,
                    Instant.now(), "#2E7D32", "Contrato"));
        } catch (Exception e) {
            log.warn("Failed to create agenda entry for signed contract {}: {}",
                    event.getReferenceNumber(), e.getMessage());
        }
    }
}
