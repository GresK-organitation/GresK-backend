package com.gresk.modules.email.infrastructure.web.dto;

import com.gresk.modules.email.domain.model.valueobject.AttachmentKind;
import jakarta.validation.constraints.NotNull;

/** ACCEPT valida el documento (opcionalmente corrigiendo su tipo); REJECT lo descarta. */
public record ReviewAttachmentRequest(
        @NotNull Decision decision,
        AttachmentKind kind
) {
    public enum Decision { ACCEPT, REJECT }
}
