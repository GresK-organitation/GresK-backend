package com.gresk.modules.email.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Respuesta manual a un correo. Sin asunto se usa "Re: <asunto original>". */
@Schema(example = """
        {"subject": "Re: Rider", "body": "Recibido. Mañana te confirmamos el backline."}""")
public record ReplyEmailRequest(
        @Size(max = 500) String subject,
        @NotBlank @Size(max = 20000) String body
) {}
