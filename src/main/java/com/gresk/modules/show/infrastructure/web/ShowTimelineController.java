package com.gresk.modules.show.infrastructure.web;

import com.gresk.modules.show.application.port.in.AddLogEntryUseCase;
import com.gresk.modules.show.application.port.in.GetShowTimelineUseCase;
import com.gresk.modules.show.infrastructure.web.dto.AddLogEntryRequest;
import com.gresk.modules.show.infrastructure.web.dto.ShowLogEntryResponse;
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
@RequestMapping("/api/v1/shows/{showId}/timeline")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Bitácora de una producción", description = "Lo que se habla, se decide y pasa, por orden. Solo se añade.")
@RequiredArgsConstructor
public class ShowTimelineController {

    private final GetShowTimelineUseCase getTimeline;
    private final AddLogEntryUseCase addLogEntry;
    private final SecurityContextService security;

    @GetMapping
    @Operation(summary = "Leer la bitácora", description = "De lo más antiguo a lo más reciente, con los cambios de estado.")
    @ApiResponse(responseCode = "200", description = "Una página de anotaciones")
    @ApiResponse(responseCode = "400", description = "Página no válida")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public PageResponse<ShowLogEntryResponse> list(@PathVariable UUID showId, @RequestParam(defaultValue = "0") int page,
                                                   @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        var entries = getTimeline.execute(showId, security.currentUserId(), PageQuery.of(page, size));
        return PageResponse.of(entries.map(ShowLogEntryResponse::from));
    }

    @PostMapping
    @Operation(summary = "Apuntar algo en la bitácora")
    @ApiResponse(responseCode = "201", description = "La anotación; `Location` es la bitácora")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ResponseEntity<ShowLogEntryResponse> add(@PathVariable UUID showId, @Valid @RequestBody AddLogEntryRequest request) {
        var entry = addLogEntry.execute(request.toCommand(showId, security.currentUserId()));
        return ResponseEntity.created(URI.create("/api/v1/shows/" + showId + "/timeline")).body(ShowLogEntryResponse.from(entry));
    }
}
