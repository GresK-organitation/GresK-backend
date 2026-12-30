package com.gresk.modules.contract.infrastructure.event;

import com.gresk.modules.contract.api.event.ContractSignedEvent;
import com.gresk.modules.contract.application.port.in.NoteSignatureInAgendaUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Apunta la firma en la agenda cuando el contrato ya ha quedado firmado. Si falla, el contrato sigue firmado. */
@Component
@RequiredArgsConstructor
public class ContractModuleEventListener {

    private final NoteSignatureInAgendaUseCase noteSignature;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(ContractSignedEvent event) {
        noteSignature.execute(event);
    }
}
