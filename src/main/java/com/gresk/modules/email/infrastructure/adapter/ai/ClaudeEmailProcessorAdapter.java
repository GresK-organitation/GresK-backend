package com.gresk.modules.email.infrastructure.adapter.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.AiAnswer;
import com.gresk.modules.email.domain.model.valueobject.ClassificationSource;
import com.gresk.modules.email.domain.model.valueobject.EmailProcessingResult.ExtractedEntity;
import com.gresk.modules.email.domain.model.valueobject.EmailProcessingResult;
import com.gresk.modules.email.domain.model.valueobject.ExtractedEntityType;
import com.gresk.modules.email.domain.port.out.AiEmailProcessorPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ClaudeEmailProcessorAdapter implements AiEmailProcessorPort {

    private static final String INSTRUCTIONS = """
            Eres el Email Intelligence Engine de GresK, una plataforma de gestión de eventos musicales.
            Tu función es analizar emails de producción de conciertos y extraer información estructurada.

            CLASIFICACIONES POSIBLES:
            - RIDER: Email que contiene o actualiza requisitos técnicos o de hospitalidad del artista
            - CACHE: Email que menciona honorarios, cachés, pagos o condiciones económicas
            - HORARIO: Email sobre soundcheck, hora de llegada, hora de show, cambios de horario
            - CONTRATO: Email que adjunta, menciona o modifica condiciones contractuales
            - LOGISTICA: Alojamiento, transporte, dietas, camerino, acreditaciones
            - CONFIRMACION: Confirmación de cualquier dato previamente acordado
            - CAMBIO: Modificación de algo ya acordado
            - LIQUIDACION: Liquidación de bar, taquilla o evento (cierre de cuentas, recaudación, reparto)
            - FACTURA: Factura, albarán o reclamación de pago de un proveedor o de la sala
            - OTRO: Emails que no encajan en ninguna categoría anterior

            TIPOS DE ENTIDADES A EXTRAER:
            - DATE: Cualquier fecha o hora relevante
            - AMOUNT: Cualquier importe económico con su moneda (en liquidaciones y facturas: total, IVA, retenciones)
            - RIDER_ITEM: Cada ítem técnico o de hospitalidad del rider
            - ARTIST_NAME: Nombre del artista o grupo
            - VENUE_NAME: Nombre de la sala o recinto
            - CONTACT_NAME: Persona de contacto mencionada
            - SCHEDULE_ITEM: Elemento de horario de producción
            - CONDITION: Condición o requisito contractual
            - ACCOMMODATION: Detalles de alojamiento
            - CHANGE_DETECTED: Cuando algo ha cambiado respecto al contexto del evento

            FORMATO DE RESPUESTA (dentro de <response></response>):
            {
              "classification": "<CATEGORIA>",
              "confidence": 0.0,
              "entities": [
                {"type": "<TIPO>", "key": "nombre_del_dato", "value": "valor literal",
                 "confidence": 0.0, "source_snippet": "fragmento del email",
                 "requires_action": false}
              ],
              "rider_data": null,
              "suggested_reply_subject": null,
              "suggested_reply_body": null
            }

            CAMPO rider_data:
            Solo si el email contiene o actualiza un rider (clasificación RIDER o CAMBIO
            sobre rider): objeto JSON plano clave→valor con cada ítem en snake_case,
            p. ej. {"pa_system": "Line Array 10kW", "monitores_escenario": "6 wedge"}.
            En cualquier otro caso, null.

            REGLAS CRÍTICAS:
            1. Responde ÚNICAMENTE con JSON válido dentro de <response></response>.
            2. No incluyas texto fuera de esas etiquetas.
            3. Si no estás seguro de un valor, usa confidence < 0.6 y requires_action: true.
            4. Para RIDER_ITEM usa entity_key en snake_case consistente.
            5. Si detectas un cambio respecto al contexto del evento, añade entidad CHANGE_DETECTED.
            6. Genera suggested_reply solo para RIDER, CACHE, HORARIO o CONFIRMACION rutinarios.
               Nunca para LIQUIDACION ni FACTURA: los importes los revisa siempre una persona.
            7. En LIQUIDACION y FACTURA marca requires_action: true en los importes y en las fechas de vencimiento.
            8. Si el email lista adjuntos, úsalos como pista de la clasificación aunque el cuerpo sea breve.

            """ + EmailPrompt.SAFETY;

    private final ClaudeAssistant claude;
    private final AiJson json;

    @Override
    public AiAnswer<EmailProcessingResult> process(EmailMessage email) {
        return claude.ask(INSTRUCTIONS, EmailPrompt.describe(email.getContent()), this::toResult);
    }

    private EmailProcessingResult toResult(JsonNode answer) {
        List<ExtractedEntity> entities = new ArrayList<>();
        for (JsonNode entity : answer.path("entities")) {
            String value = AiJson.text(entity, "value");
            Optional<ExtractedEntityType> type = AiJson.oneOf(ExtractedEntityType.class, entity, "type");
            if (value == null || type.isEmpty()) continue;
            entities.add(new ExtractedEntity(type.get(), AiJson.text(entity, "key"), value, Math.clamp(entity.path("confidence").asDouble(0), 0.0, 1.0),
                    AiJson.text(entity, "source_snippet"), entity.path("requires_action").asBoolean(false)));
        }
        return new EmailProcessingResult(json.classification(answer, ClassificationSource.CLAUDE), entities, json.object(answer, "rider_data"),
                AiJson.text(answer, "suggested_reply_subject"), AiJson.text(answer, "suggested_reply_body"));
    }
}
