package com.gresk.modules.email.infrastructure.adapter.ai;

import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.ClassificationResult;
import com.gresk.modules.email.domain.model.valueobject.ClassificationSource;
import com.gresk.modules.email.domain.port.out.LocalEmailClassifierPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Optional;

/** Es opcional: si no está instalado o no contesta, el correo pasa a la capa siguiente. */
@Slf4j
@Component
@RequiredArgsConstructor
public class OllamaEmailClassifierAdapter implements LocalEmailClassifierPort {

    private static final String INSTRUCTIONS = """
            Eres un clasificador de emails para una promotora de conciertos.
            Clasifica el email en UNA de estas categorías:
            RIDER (requisitos técnicos/hospitality), CACHE (honorarios y pagos),
            HORARIO (horarios y llegadas), CONTRATO (contratos y firmas),
            LOGISTICA (transporte y alojamiento), CONFIRMACION (confirmaciones),
            CAMBIO (cambios sobre lo acordado), LIQUIDACION (liquidaciones de bar, taquilla o evento),
            FACTURA (facturas y albaranes), OTRO (cualquier otra cosa).
            Si el email lista adjuntos, úsalos como pista.
            Responde SOLO con JSON válido, sin texto adicional:
            {"classification": "<CATEGORIA>", "confidence": <0.0-1.0>}

            """ + EmailPrompt.SAFETY;

    private final OllamaChatModel model;
    private final AiJson json;

    @Override
    public Optional<ClassificationResult> classify(EmailMessage email) {
        try {
            ChatResponse response = model.call(new Prompt(List.of(new SystemMessage(INSTRUCTIONS), new UserMessage(EmailPrompt.describe(email.getContent())))));
            return json.parse(response.getResult().getOutput().getText()).map(node -> json.classification(node, ClassificationSource.OLLAMA));
        } catch (TransientAiException | NonTransientAiException | RestClientException e) {
            log.debug("Ollama no está disponible: {}", e.getClass().getSimpleName());
            return Optional.empty();
        }
    }
}
