package com.gresk.modules.finance.infrastructure.web;

import com.gresk.modules.finance.application.dto.InvoicePdf;
import com.gresk.modules.finance.application.port.in.GenerateInvoicePdfUseCase;
import com.gresk.modules.finance.application.port.in.IssueInvoiceUseCase;
import com.gresk.modules.finance.application.port.in.ListEventInvoicesUseCase;
import com.gresk.modules.finance.application.port.in.MarkInvoicePaidUseCase;
import com.gresk.modules.finance.application.port.in.RectifyInvoiceUseCase;
import com.gresk.modules.finance.domain.model.Invoice;
import com.gresk.modules.finance.infrastructure.web.dto.InvoiceResponse;
import com.gresk.modules.finance.infrastructure.web.dto.IssueInvoiceRequest;
import com.gresk.modules.finance.infrastructure.web.dto.RectifyInvoiceRequest;
import com.gresk.modules.finance.infrastructure.web.mapper.InvoiceWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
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
@RequestMapping("/api/v1/finance/invoices")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Facturas emitidas", description = "Las que emite la promotora: patrocinios, colaboraciones… Una vez emitidas no se modifican, se rectifican")
@RequiredArgsConstructor
public class InvoiceController {

    private final IssueInvoiceUseCase issueInvoice;
    private final RectifyInvoiceUseCase rectifyInvoice;
    private final MarkInvoicePaidUseCase markInvoicePaid;
    private final GenerateInvoicePdfUseCase generatePdf;
    private final ListEventInvoicesUseCase listInvoices;
    private final InvoiceWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Emitir una factura",
            description = "Lleva el siguiente número de su serie y año. La emite la promotora con los datos de empresa de sus contratos.")
    @ApiResponse(responseCode = "201", description = "La factura, con la dirección de las de su concierto en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos o fecha futura")
    @ApiResponse(responseCode = "404", description = "El concierto no existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Faltan los datos fiscales de la promotora, o ya hay una factura con fecha posterior")
    public ResponseEntity<InvoiceResponse> issue(@Valid @RequestBody IssueInvoiceRequest request) {
        return created(issueInvoice.execute(request.toCommand(security.currentUserId())));
    }

    @PostMapping("/{invoiceId}/rectify")
    @Operation(summary = "Rectificar una factura",
            description = "Emite otra, en la serie de rectificativas, con los mismos importes en negativo. La original no cambia.")
    @ApiResponse(responseCode = "201", description = "La rectificativa, con la dirección de las facturas de su concierto en `Location`")
    @ApiResponse(responseCode = "400", description = "Falta el motivo")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Ya está rectificada")
    @ApiResponse(responseCode = "422", description = "Es una rectificativa, o faltan los datos fiscales de la promotora")
    public ResponseEntity<InvoiceResponse> rectify(@PathVariable UUID invoiceId, @Valid @RequestBody RectifyInvoiceRequest request) {
        return created(rectifyInvoice.execute(invoiceId, security.currentUserId(), request.reason()));
    }

    @PostMapping("/{invoiceId}/mark-paid")
    @Operation(summary = "Marcar una factura como cobrada", description = "En una rectificativa, que se ha devuelto el dinero.")
    @ApiResponse(responseCode = "200", description = "La factura")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Ya está cobrada o anulada")
    public InvoiceResponse markPaid(@PathVariable UUID invoiceId) {
        return mapper.toResponse(markInvoicePaid.execute(invoiceId, security.currentUserId()));
    }

    @GetMapping("/{invoiceId}/pdf")
    @Operation(summary = "Descargar una factura en PDF")
    @ApiResponse(responseCode = "200", description = "El PDF")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ResponseEntity<byte[]> pdf(@PathVariable UUID invoiceId) {
        InvoicePdf pdf = generatePdf.execute(invoiceId, security.currentUserId());
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(pdf.invoiceNumber() + ".pdf").build().toString())
                .body(pdf.content());
    }

    @GetMapping("/events/{eventId}")
    @Operation(summary = "Las facturas emitidas de un concierto", description = "La más reciente primero, con las rectificativas.")
    @ApiResponse(responseCode = "200", description = "Una página de facturas")
    public PageResponse<InvoiceResponse> list(@PathVariable UUID eventId, @RequestParam(defaultValue = "0") int page,
                                              @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listInvoices.execute(eventId, security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    private ResponseEntity<InvoiceResponse> created(Invoice invoice) {
        return ResponseEntity.created(URI.create("/api/v1/finance/invoices/events/" + invoice.getEventId().value())).body(mapper.toResponse(invoice));
    }
}
