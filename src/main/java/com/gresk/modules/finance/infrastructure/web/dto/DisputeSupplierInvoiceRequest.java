package com.gresk.modules.finance.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

public record DisputeSupplierInvoiceRequest(@Schema(example = "Falta un técnico de los dos contratados") @Size(max = 500) String reason) {}
