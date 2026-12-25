package com.gresk.modules.rider.infrastructure.web;

import com.gresk.modules.rider.application.port.in.ListRidersUseCase;
import com.gresk.modules.rider.infrastructure.web.dto.RiderResponse;
import com.gresk.modules.rider.infrastructure.web.mapper.RiderWebMapper;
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

@RestController
@RequestMapping("/api/v1/artists/{artistId}/riders")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Riders")
@RequiredArgsConstructor
public class ArtistRiderController {

    private final ListRidersUseCase listRiders;
    private final RiderWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping
    @Operation(summary = "Ver los riders de un artista", description = "El último actualizado primero, archivados incluidos.")
    @ApiResponse(responseCode = "200", description = "Una página de riders, vacía si no tiene")
    @ApiResponse(responseCode = "400", description = "Página no válida")
    @ApiResponse(responseCode = "404", description = "El artista no existe o es de otra promotora")
    public PageResponse<RiderResponse> list(
            @PathVariable UUID artistId,
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listRiders.execute(security.currentUserId(), artistId, PageQuery.of(page, size)).map(mapper::toResponse));
    }
}
