package com.gresk.modules.rider.infrastructure.web;

import com.gresk.modules.rider.application.port.in.GetPublicRiderUseCase;
import com.gresk.modules.rider.infrastructure.web.dto.PublicRiderResponse;
import com.gresk.modules.rider.infrastructure.web.mapper.RiderWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/riders")
@Tag(name = "Riders")
@RequiredArgsConstructor
public class PublicRiderController {

    private final GetPublicRiderUseCase getPublicRider;
    private final RiderWebMapper mapper;

    @GetMapping("/{riderId}/public/{token}")
    @Operation(summary = "Ver un rider compartido", description = "Sin cuenta, con el token del enlace. Solo lectura. Cuenta la visita.")
    @ApiResponse(responseCode = "200", description = "El rider")
    @ApiResponse(responseCode = "404", description = "El enlace no es válido, ha caducado o se ha revocado")
    public PublicRiderResponse get(@PathVariable UUID riderId, @PathVariable String token) {
        return mapper.toPublicResponse(getPublicRider.execute(riderId, token));
    }
}
