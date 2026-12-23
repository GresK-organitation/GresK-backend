package com.gresk.modules.logistics.infrastructure.web;

import com.gresk.modules.logistics.application.port.in.GenerateTourBookPdfUseCase;
import com.gresk.modules.logistics.application.port.in.GenerateTourBookUseCase;
import com.gresk.modules.logistics.infrastructure.web.dto.TourBookResponse;
import com.gresk.modules.logistics.infrastructure.web.mapper.TourWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/logistics/tours/{id}/tour-book")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Logística: giras")
@RequiredArgsConstructor
public class TourBookController {

    private final GenerateTourBookUseCase generateTourBook;
    private final GenerateTourBookPdfUseCase generatePdf;
    private final TourWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping
    @Operation(summary = "El libro de gira",
            description = "Día a día: horarios de cada reserva, trayectos y hotel, más los documentos que caducan antes de que acabe la gira.")
    @ApiResponse(responseCode = "200", description = "El libro, compuesto en el momento")
    @ApiResponse(responseCode = "404", description = "La gira no existe o es de otra promotora")
    public TourBookResponse get(@PathVariable UUID id) {
        return mapper.toResponse(generateTourBook.execute(id, security.currentUserId()));
    }

    @GetMapping(value = "/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(summary = "El libro de gira en PDF")
    @ApiResponse(responseCode = "200", description = "El PDF, para descargar")
    @ApiResponse(responseCode = "404", description = "La gira no existe o es de otra promotora")
    public ResponseEntity<byte[]> pdf(@PathVariable UUID id) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"tour-book-" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(generatePdf.execute(id, security.currentUserId()));
    }
}
