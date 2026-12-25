package com.gresk.modules.contract.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record SignedPdfResponse(@Schema(description = "Enlace temporal") String url) {}
