package com.gresk.modules.passport.infrastructure.web;

import com.gresk.modules.passport.application.command.ConfigureEarlyAccessCommand;
import com.gresk.modules.passport.application.port.in.ConfigureEarlyAccessUseCase;
import com.gresk.modules.passport.application.port.in.GetEarlyAccessUseCase;
import com.gresk.modules.passport.application.port.in.RedeemEarlyAccessUseCase;
import com.gresk.modules.passport.infrastructure.web.dto.ConfigureEarlyAccessRequest;
import com.gresk.modules.passport.infrastructure.web.dto.EarlyAccessResponse;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events/{eventId}/early-access")
@Tag(name = "Acceso anticipado", description = "Plazas de un evento para los fans con más nivel")
@RequiredArgsConstructor
public class EarlyAccessController {

    private final GetEarlyAccessUseCase getEarlyAccess;
    private final ConfigureEarlyAccessUseCase configure;
    private final RedeemEarlyAccessUseCase redeem;
    private final SecurityContextService security;

    @GetMapping
    @Operation(summary = "El acceso anticipado de un evento", description = "Público. Con sesión dice además si ya lo he canjeado.")
    @ApiResponse(responseCode = "200", description = "Su configuración; `enabled: false` si no tiene")
    public EarlyAccessResponse get(@PathVariable UUID eventId) {
        return getEarlyAccess.execute(eventId, security.findCurrentUserId().orElse(null)).map(EarlyAccessResponse::of)
                .orElse(EarlyAccessResponse.NONE);
    }

    @PutMapping
    @PreAuthorize("hasRole('PROMOTER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Configurar el acceso anticipado de un evento mío",
            description = "Mientras está activo solo compra quien lo ha canjeado. Al desactivarlo se abre la venta a todos.")
    @ApiResponse(responseCode = "204", description = "Guardado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El evento no existe o no es mío")
    public void configure(@PathVariable UUID eventId, @Valid @RequestBody ConfigureEarlyAccessRequest request) {
        configure.execute(new ConfigureEarlyAccessCommand(security.currentUserId(), eventId, request.enabled(), request.minLevel(),
                request.quota()));
    }

    @PostMapping("/redeem")
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Canjear el acceso anticipado", description = "Una vez por persona y evento, hasta agotar el cupo.")
    @ApiResponse(responseCode = "204", description = "Canjeado")
    @ApiResponse(responseCode = "403", description = "Mi nivel no llega o está desactivado")
    @ApiResponse(responseCode = "404", description = "El evento no tiene acceso anticipado")
    @ApiResponse(responseCode = "409", description = "Ya lo había canjeado")
    @ApiResponse(responseCode = "422", description = "No quedan plazas")
    public void redeem(@PathVariable UUID eventId) {
        redeem.execute(security.currentUserId(), eventId);
    }
}
