package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.ThreadNegotiation;

import java.util.UUID;

/** Resume la negociación de un hilo con la IA. */
public interface SummarizeThreadUseCase {

    /** Con un mensaje nuevo. Para no gastar, no hace nada si el hilo es un solo mensaje sin producción o si el resumen ya está al día. */
    void refreshIfNeeded(UUID promoterId, String threadId);

    /** Porque lo pide la promotora. */
    ThreadNegotiation refresh(UUID emailId, UUID promoterId);
}
