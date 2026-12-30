package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.application.dto.SettlementDetails;

import java.util.UUID;

/** Cierra la liquidación y deja un único plazo pendiente: lo que le toca al artista menos lo que ya se le ha pagado. Hasta que empieza el concierto no se puede. */
public interface ApproveSettlementUseCase {

    SettlementDetails execute(UUID settlementId, UUID promoterId);
}
