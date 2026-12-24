package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.exception.AiBadResponseException;
import com.gresk.modules.email.domain.exception.AiUnavailableException;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.AiAnswer;
import com.gresk.modules.email.domain.model.valueobject.EmailProcessingResult;

/** Claude: clasifica un correo, saca los datos que trae y puede proponer una respuesta. Se paga por uso: solo cuando lo barato no basta. */
public interface AiEmailProcessorPort {

    /**
     * Llama a Claude: fuera de una transacción.
     *
     * @throws AiUnavailableException si no contesta
     * @throws AiBadResponseException si contesta otra cosa
     */
    AiAnswer<EmailProcessingResult> process(EmailMessage email);
}
