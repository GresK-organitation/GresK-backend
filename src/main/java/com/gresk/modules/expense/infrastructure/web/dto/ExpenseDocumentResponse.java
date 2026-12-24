package com.gresk.modules.expense.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ExpenseDocumentResponse(@Schema(description = "Caduca a los pocos minutos") String url) {}
