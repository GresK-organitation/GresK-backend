package com.gresk.modules.show.infrastructure.web;

import com.gresk.modules.show.application.command.DuplicateShowCommand;
import com.gresk.modules.show.application.port.in.CreateShowUseCase;
import com.gresk.modules.show.application.port.in.DuplicateShowUseCase;
import com.gresk.modules.show.application.port.in.GetShowUseCase;
import com.gresk.modules.show.application.port.in.ListShowsUseCase;
import com.gresk.modules.show.application.port.in.RunViabilitySimulationUseCase;
import com.gresk.modules.show.application.port.in.SelectVenueUseCase;
import com.gresk.modules.show.application.port.in.SetListingDraftUseCase;
import com.gresk.modules.show.application.port.in.UpdateShowDetailsUseCase;
import com.gresk.modules.show.application.query.ListShowsQuery;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.ShowStatus;
import com.gresk.modules.show.infrastructure.web.dto.CreateShowRequest;
import com.gresk.modules.show.infrastructure.web.dto.DuplicateShowRequest;
import com.gresk.modules.show.infrastructure.web.dto.FinancialViabilityReportResponse;
import com.gresk.modules.show.infrastructure.web.dto.RunViabilitySimulationRequest;
import com.gresk.modules.show.infrastructure.web.dto.SelectVenueRequest;
import com.gresk.modules.show.infrastructure.web.dto.SetListingDraftRequest;
import com.gresk.modules.show.infrastructure.web.dto.ShowResponse;
import com.gresk.modules.show.infrastructure.web.dto.UpdateShowDetailsRequest;
import com.gresk.modules.show.infrastructure.web.mapper.ShowWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.FileUploads;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shows")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Producciones", description = "El expediente de cada concierto de la promotora, de la idea a la liquidación")
@RequiredArgsConstructor
public class ShowController {

    private final CreateShowUseCase createShow;
    private final DuplicateShowUseCase duplicateShow;
    private final UpdateShowDetailsUseCase updateShowDetails;
    private final SelectVenueUseCase selectVenue;
    private final SetListingDraftUseCase setListingDraft;
    private final RunViabilitySimulationUseCase runViabilitySimulation;
    private final GetShowUseCase getShow;
    private final ListShowsUseCase listShows;
    private final ShowWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Crear una producción", description = "En borrador. La fecha puede faltar o cambiar hasta confirmarla.")
    @ApiResponse(responseCode = "201", description = "La producción, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    public ResponseEntity<ShowResponse> create(@Valid @RequestBody CreateShowRequest request) {
        return created(createShow.execute(request.toCommand(security.currentUserId())));
    }

    @PostMapping("/{showId}/duplicate")
    @Operation(summary = "Duplicar una producción",
            description = "Copia el recinto, la simulación y la ficha de venta a un borrador nuevo. Ni la fecha, ni el estado, ni la portada.")
    @ApiResponse(responseCode = "201", description = "El borrador nuevo, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ResponseEntity<ShowResponse> duplicate(@PathVariable UUID showId, @Valid @RequestBody DuplicateShowRequest request) {
        return created(duplicateShow.execute(new DuplicateShowCommand(showId, security.currentUserId(), request.name())));
    }

    @GetMapping
    @Operation(summary = "Mis producciones", description = "La más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Una página de producciones")
    @ApiResponse(responseCode = "400", description = "Página o estado no válidos")
    public PageResponse<ShowResponse> list(
            @Parameter(description = "Solo las que estén en este estado") @RequestParam(required = false) ShowStatus status,
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        var query = new ListShowsQuery(security.currentUserId(), status, PageQuery.of(page, size));
        return PageResponse.of(listShows.execute(query).map(mapper::toResponse));
    }

    @GetMapping("/{showId}")
    @Operation(summary = "Una producción")
    @ApiResponse(responseCode = "200", description = "La producción")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public ShowResponse getById(@PathVariable UUID showId) {
        return mapper.toResponse(getShow.execute(showId, security.currentUserId()));
    }

    @PutMapping("/{showId}")
    @Operation(summary = "Cambiar el nombre y la fecha", description = "No cambia la ficha de venta, si ya existe: hay que volver a guardarla.")
    @ApiResponse(responseCode = "200", description = "La producción actualizada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Ya está confirmada o cancelada")
    public ShowResponse updateDetails(@PathVariable UUID showId, @Valid @RequestBody UpdateShowDetailsRequest request) {
        return mapper.toResponse(updateShowDetails.execute(request.toCommand(showId, security.currentUserId())));
    }

    @PutMapping("/{showId}/venue")
    @Operation(summary = "Elegir el recinto y su aforo", description = "La producción se queda con una copia de los datos de la sala.")
    @ApiResponse(responseCode = "200", description = "La producción actualizada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe la producción, la sala o el aforo")
    @ApiResponse(responseCode = "422", description = "Ya está confirmada o cancelada")
    public ShowResponse selectVenue(@PathVariable UUID showId, @Valid @RequestBody SelectVenueRequest request) {
        return mapper.toResponse(selectVenue.execute(request.toCommand(showId, security.currentUserId())));
    }

    @PutMapping(path = "/{showId}/listing", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Guardar la ficha de venta", description = """
            Crea o cambia el evento que verá el público, en borrador hasta abrir la venta. El recinto, el nombre y la fecha son los de \
            la producción. Sin `coverImage` se conserva la portada que hubiera.""")
    @ApiResponse(responseCode = "200", description = "La producción, con el evento en `linkedMarketplaceEventId`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "La venta ya está abierta o el aforo supera el del recinto")
    public ShowResponse setListing(@PathVariable UUID showId, @RequestPart("data") @Valid SetListingDraftRequest request,
                                   @RequestPart(value = "coverImage", required = false) MultipartFile coverImage) {
        var command = request.toCommand(showId, security.currentUserId(), FileUploads.coverImage(coverImage));
        return mapper.toResponse(setListingDraft.execute(command));
    }

    @PostMapping("/{showId}/simulate")
    @Operation(summary = "Simular la viabilidad", description = "Guarda los costes e ingresos previstos y calcula el punto de equilibrio.")
    @ApiResponse(responseCode = "200", description = "El resultado de la simulación")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "422", description = "Falta el recinto, o ya está confirmada o cancelada")
    public FinancialViabilityReportResponse simulate(@PathVariable UUID showId, @Valid @RequestBody RunViabilitySimulationRequest request) {
        return FinancialViabilityReportResponse.from(
                runViabilitySimulation.execute(request.toCommand(showId, security.currentUserId())));
    }

    private ResponseEntity<ShowResponse> created(Show show) {
        return ResponseEntity.created(URI.create("/api/v1/shows/" + show.getId())).body(mapper.toResponse(show));
    }
}
