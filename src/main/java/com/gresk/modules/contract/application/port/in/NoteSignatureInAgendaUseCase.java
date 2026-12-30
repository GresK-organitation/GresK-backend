package com.gresk.modules.contract.application.port.in;

import com.gresk.modules.contract.api.event.ContractSignedEvent;

public interface NoteSignatureInAgendaUseCase {

    /** Apunta en la agenda que se ha firmado una actuación vinculada a un evento. El resto de contratos no se apunta. */
    void execute(ContractSignedEvent signed);
}
