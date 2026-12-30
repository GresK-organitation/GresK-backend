package com.gresk.modules.passport.infrastructure.web;

import com.gresk.modules.passport.application.command.RevokeStampCommand;
import com.gresk.modules.passport.application.port.in.GetPassportUseCase;
import com.gresk.modules.passport.application.port.in.RevokeStampUseCase;
import com.gresk.modules.passport.infrastructure.web.dto.PassportResponse;
import com.gresk.modules.passport.infrastructure.web.dto.RevokeStampRequest;
import com.gresk.modules.passport.infrastructure.web.mapper.PassportWebMapper;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Pasaporte", description = "Sellos de los conciertos a los que se ha ido, nivel e insignias")
@RequiredArgsConstructor
public class PassportController {

    private final GetPassportUseCase getPassport;
    private final RevokeStampUseCase revokeStamp;
    private final PassportWebMapper mapper;
    private final SecurityContextService security;

    @GetMapping("/users/me/passport")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Mi pasaporte", description = "Nivel, sellos e insignias. Quien no ha ido a nada tiene uno Bronce y vacío.")
    @ApiResponse(responseCode = "200", description = "El pasaporte")
    public PassportResponse mine() {
        return mapper.toResponse(getPassport.execute(security.currentUserId()));
    }

    @PostMapping("/passport/stamps/{stampId}/revoke")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Retirar un sello", description = "Por fraude o una disputa. El nivel puede bajar; las insignias se quedan.")
    @ApiResponse(responseCode = "204", description = "Retirado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe")
    @ApiResponse(responseCode = "409", description = "Ya estaba retirado")
    public void revoke(@PathVariable UUID stampId, @Valid @RequestBody RevokeStampRequest request) {
        revokeStamp.execute(new RevokeStampCommand(stampId, request.reasonCode(), request.detail()));
    }
}
