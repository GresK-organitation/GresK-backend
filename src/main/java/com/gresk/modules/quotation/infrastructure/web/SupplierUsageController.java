package com.gresk.modules.quotation.infrastructure.web;

import com.gresk.modules.quotation.application.usecase.GetSupplierUsageUseCase;
import com.gresk.modules.quotation.domain.port.out.SupplierUsageQueryPort.SupplierUsageLine;
import com.gresk.modules.quotation.domain.port.out.SupplierUsageQueryPort.SupplierUsageSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Historial de uso de los proveedores de la promotora, derivado de las cotizaciones de sus eventos.
 * Vive en {@code quotation} porque las líneas de cotización son el único vínculo proveedor↔producción.
 */
@RestController
@RequestMapping("/api/v1/suppliers")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
public class SupplierUsageController {

    private final GetSupplierUsageUseCase usageUseCase;

    /** Resumen de todos los proveedores con uso, para pintar el directorio sin una llamada por tarjeta. */
    @GetMapping("/usage-summary")
    public List<SupplierUsageSummary> summary(@AuthenticationPrincipal String promoterId) {
        return usageUseCase.summaries(promoterId);
    }

    @GetMapping("/{supplierId}/usage")
    public List<SupplierUsageLine> usage(@AuthenticationPrincipal String promoterId,
                                          @PathVariable String supplierId) {
        return usageUseCase.lines(promoterId, supplierId);
    }
}
