package com.gresk.modules.trends.application.port.in;

import com.gresk.modules.trends.domain.model.ChronicleId;

/** Un admin retira una crónica sin rechazar su medio. Falla con 404 si no existe y con 409 si ya estaba oculta. */
public interface HideChronicleUseCase {

    void execute(ChronicleId id);
}
