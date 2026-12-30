package com.gresk.modules.email.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

/** @param editedBody lo que se envía en lugar del borrador; sin él se envía tal cual */
@Schema(example = """
        {"editedBody": "Hola: confirmamos la prueba de sonido a las 18:00."}""")
public record ApproveDraftRequest(@Size(max = 20000) String editedBody) {}
