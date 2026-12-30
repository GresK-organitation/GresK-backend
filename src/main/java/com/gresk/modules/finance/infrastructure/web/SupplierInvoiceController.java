package com.gresk.modules.finance.infrastructure.web;

import com.gresk.modules.finance.application.port.in.DisputeSupplierInvoiceUseCase;
import com.gresk.modules.finance.application.port.in.ListEventSupplierInvoicesUseCase;
import com.gresk.modules.finance.application.port.in.MarkSupplierInvoicePaidUseCase;
import com.gresk.modules.finance.application.port.in.RegisterSupplierInvoiceUseCase;
import com.gresk.modules.finance.application.port.in.ValidateSupplierInvoiceUseCase;
import com.gresk.modules.finance.infrastructure.web.dto.DisputeSupplierInvoiceRequest;
import com.gresk.modules.finance.infrastructure.web.dto.RegisterSupplierInvoiceRequest;
import com.gresk.modules.finance.infrastructure.web.dto.SupplierInvoiceResponse;
import com.gresk.modules.finance.infrastructure.web.mapper.BudgetWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/finance/supplier-invoices")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Facturas de proveedor", description = "Las que recibe la promotora, comparadas con el presupuesto")
@RequiredArgsConstructor
public class SupplierInvoiceController {

    private final RegisterSupplierInvoiceUseCase registerInvoice;
    private final ValidateSupplierInvoiceUseCase validateInvoice;
    private final DisputeSupplierInvoiceUseCase disputeInvoice;
    private final MarkSupplierInvoicePaidUseCase markInvoicePaid;
    private final ListEventSupplierInvoicesUseCase listInvoices;
    private final BudgetWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Registrar una factura recibida", description = "Pasarse del presupuesto avisa, pero no lo impide.")
    @ApiResponse(responseCode = "201", description = "La factura, con la dirección de las de su concierto en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El concierto no tiene presupuesto, el coste no es suyo o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Ya hay otra factura con ese número del mismo proveedor")
    @ApiResponse(responseCode = "422", description = "Moneda distinta de la del concierto")
    public ResponseEntity<SupplierInvoiceResponse> register(@Valid @RequestBody RegisterSupplierInvoiceRequest request) {
        SupplierInvoiceResponse invoice = mapper.toResponse(registerInvoice.execute(request.toCommand(security.currentUserId())));
        return ResponseEntity.created(URI.create("/api/v1/finance/supplier-invoices/events/" + invoice.linkedEventId())).body(invoice);
    }

    @PostMapping("/{invoiceId}/validate")
    @Operation(summary = "Dar por buena una factura")
    @ApiResponse(responseCode = "200", description = "La factura validada")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "No está pendiente de revisar")
    public SupplierInvoiceResponse validate(@PathVariable UUID invoiceId) {
        return mapper.toResponse(validateInvoice.execute(invoiceId, security.currentUserId()));
    }

    @PostMapping("/{invoiceId}/dispute")
    @Operation(summary = "Disputar una factura")
    @ApiResponse(responseCode = "200", description = "La factura en disputa")
    @ApiResponse(responseCode = "400", description = "Motivo demasiado largo")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Ya está pagada")
    public SupplierInvoiceResponse dispute(@PathVariable UUID invoiceId, @Valid @RequestBody DisputeSupplierInvoiceRequest request) {
        return mapper.toResponse(disputeInvoice.execute(invoiceId, security.currentUserId(), request.reason()));
    }

    @PostMapping("/{invoiceId}/mark-paid")
    @Operation(summary = "Marcar una factura validada como pagada")
    @ApiResponse(responseCode = "200", description = "La factura pagada")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "No está validada")
    public SupplierInvoiceResponse markPaid(@PathVariable UUID invoiceId) {
        return mapper.toResponse(markInvoicePaid.execute(invoiceId, security.currentUserId()));
    }

    @GetMapping("/events/{eventId}")
    @Operation(summary = "Las facturas recibidas de un concierto", description = "La más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Una página de facturas")
    public PageResponse<SupplierInvoiceResponse> list(@PathVariable UUID eventId, @RequestParam(defaultValue = "0") int page,
                                                      @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listInvoices.execute(eventId, security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }
}
