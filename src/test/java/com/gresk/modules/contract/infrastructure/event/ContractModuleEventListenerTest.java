package com.gresk.modules.contract.infrastructure.event;

import com.gresk.modules.contract.api.event.ContractSignedEvent;
import com.gresk.modules.contract.application.port.in.NoteSignatureInAgendaUseCase;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ContractModuleEventListenerTest {

    @Test
    void laFirma_seApuntaEnLaAgenda() {
        NoteSignatureInAgendaUseCase note = mock(NoteSignatureInAgendaUseCase.class);
        ContractSignedEvent signed = new ContractSignedEvent(UUID.randomUUID(), UUID.randomUUID(), "PERFORMANCE", UUID.randomUUID(), "GRK-1", null, null, null);
        new ContractModuleEventListener(note).on(signed);
        verify(note).execute(signed);
    }
}
