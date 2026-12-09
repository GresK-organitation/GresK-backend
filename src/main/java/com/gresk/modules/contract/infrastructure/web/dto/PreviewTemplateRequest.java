package com.gresk.modules.contract.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record PreviewTemplateRequest(
        @NotBlank String bodyMarkdown,
        String           contractId   // opcional
) {}
