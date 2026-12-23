package com.gresk.modules.quotation.infrastructure.web;

import com.gresk.modules.quotation.application.port.in.ListSupplierUsageUseCase;
import com.gresk.modules.quotation.application.port.in.SummarizeSupplierUsageUseCase;
import com.gresk.modules.quotation.infrastructure.web.dto.SupplierUsageLineResponse;
import com.gresk.modules.quotation.infrastructure.web.dto.SupplierUsageSummaryResponse;
import com.gresk.modules.quotation.infrastructure.web.mapper.QuotationWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Cuelga de los proveedores, pero vive aquí: son las cotizaciones las que saben dónde se ha contado con cada uno. */
@RestController
@RequestMapping("/api/v1/suppliers")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Proveedores")
@RequiredArgsConstructor
public class SupplierUsageController {

    private final SummarizeSupplierUsageUseCase summarizeUsage;
    private final ListSupplierUsageUseCase listUsage;
    private final QuotationWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping("/usage-summary")
    @Operation(summary = "Con qué proveedores he contado", description = "Uno por proveedor con alguna línea en una cotización, el más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Una página de resúmenes")
    @ApiResponse(responseCode = "400", description = "Página no válida")
    public PageResponse<SupplierUsageSummaryResponse> summary(@RequestParam(defaultValue = "0") int page,
                                                              @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(summarizeUsage.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/{supplierId}/usage")
    @Operation(summary = "En qué conciertos he contado con un proveedor", description = "Línea a línea, del concierto más reciente al más antiguo.")
    @ApiResponse(responseCode = "200", description = "Una página de líneas; vacía si nunca se ha contado con él")
    @ApiResponse(responseCode = "400", description = "Página no válida")
    public PageResponse<SupplierUsageLineResponse> usage(@PathVariable UUID supplierId, @RequestParam(defaultValue = "0") int page,
                                                         @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listUsage.execute(supplierId, security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }
}
