package com.gresk.modules.email.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Respuesta manual a un correo. Sin asunto se usa "Re: <asunto original>". */
public record ReplyEmailRequest(
        @Size(max = 500) String subject,
        @NotBlank @Size(max = 20000) String body
) {}
