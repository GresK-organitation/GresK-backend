package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.agenda.api.AgendaApi;
import com.gresk.modules.agenda.api.NewTask;
import com.gresk.modules.contract.api.event.ContractSignedEvent;
import com.gresk.modules.contract.application.port.in.NoteSignatureInAgendaUseCase;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.service.ContractTokens;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class NoteSignatureInAgendaService implements NoteSignatureInAgendaUseCase {

    private static final String COLOR = "#2E7D32";
    private static final String LABEL = "Contrato";

    private final AgendaApi agenda;

    @Override
    public void execute(ContractSignedEvent signed) {
        if (!ContractType.PERFORMANCE.name().equals(signed.type()) || signed.eventId() == null) return;
        agenda.addTask(new NewTask(signed.contractId(), signed.promoterId(), "Contrato firmado: " + signed.referenceNumber(), description(signed),
                Instant.now(), COLOR, LABEL));
    }

    private static String description(ContractSignedEvent signed) {
        String text = "Contrato de actuación firmado";
        if (signed.counterparty() != null) text += " con " + signed.counterparty();
        if (signed.fee() != null) text += ". Caché: " + ContractTokens.money(signed.fee(), signed.currency());
        return text;
    }
}
