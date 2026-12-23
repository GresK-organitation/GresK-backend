package com.gresk.modules.rider.infrastructure.web;

import com.gresk.modules.rider.application.command.ProposeSubstitutionCommand;
import com.gresk.modules.rider.application.port.in.AddLineItemUseCase;
import com.gresk.modules.rider.application.port.in.DecideSubstitutionUseCase;
import com.gresk.modules.rider.application.port.in.ProposeSubstitutionUseCase;
import com.gresk.modules.rider.application.port.in.RemoveLineItemUseCase;
import com.gresk.modules.rider.application.port.in.SetLineItemFulfillmentUseCase;
import com.gresk.modules.rider.application.port.in.UpdateLineItemUseCase;
import com.gresk.modules.rider.infrastructure.web.dto.DecideSubstitutionRequest;
import com.gresk.modules.rider.infrastructure.web.dto.ProposeSubstitutionRequest;
import com.gresk.modules.rider.infrastructure.web.dto.RiderLineItemResponse;
import com.gresk.modules.rider.infrastructure.web.dto.RiderResponse;
import com.gresk.modules.rider.infrastructure.web.dto.SaveLineItemRequest;
import com.gresk.modules.rider.infrastructure.web.dto.SetFulfillmentRequest;
import com.gresk.modules.rider.infrastructure.web.mapper.RiderWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/riders/{riderId}/line-items")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Riders")
@RequiredArgsConstructor
public class RiderLineItemController {

    private final AddLineItemUseCase addItem;
    private final UpdateLineItemUseCase updateItem;
    private final RemoveLineItemUseCase removeItem;
    private final SetLineItemFulfillmentUseCase setFulfillment;
    private final ProposeSubstitutionUseCase proposeSubstitution;
    private final DecideSubstitutionUseCase decideSubstitution;
    private final RiderWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Añadir un ítem")
    @ApiResponse(responseCode = "201", description = "El ítem; `Location` es la dirección del rider, que es donde se consulta")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El rider no existe o es de otra promotora")
    public ResponseEntity<RiderLineItemResponse> add(@PathVariable UUID riderId, @Valid @RequestBody SaveLineItemRequest request) {
        RiderLineItemResponse added = mapper.toResponse(addItem.execute(riderId, security.currentUserId(), request.toItem()));
        return ResponseEntity.created(URI.create("/api/v1/riders/" + riderId)).body(added);
    }

    @PutMapping("/{lineItemId}")
    @Operation(summary = "Cambiar un ítem", description = "Conserva quién lo pone. La alternativa propuesta se pierde si pasa a pedir otra cosa.")
    @ApiResponse(responseCode = "200", description = "El rider actualizado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El rider o el ítem no existen, o el rider es de otra promotora")
    public RiderResponse update(@PathVariable UUID riderId, @PathVariable UUID lineItemId, @Valid @RequestBody SaveLineItemRequest request) {
        return mapper.toResponse(updateItem.execute(riderId, security.currentUserId(), lineItemId, request.toItem()));
    }

    @DeleteMapping("/{lineItemId}")
    @Operation(summary = "Quitar un ítem")
    @ApiResponse(responseCode = "204", description = "Quitado")
    @ApiResponse(responseCode = "404", description = "El rider o el ítem no existen, o el rider es de otra promotora")
    public ResponseEntity<Void> remove(@PathVariable UUID riderId, @PathVariable UUID lineItemId) {
        removeItem.execute(riderId, security.currentUserId(), lineItemId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{lineItemId}/fulfillment")
    @Operation(summary = "Indicar quién pone un ítem")
    @ApiResponse(responseCode = "200", description = "El rider actualizado")
    @ApiResponse(responseCode = "400", description = "Origen no válido")
    @ApiResponse(responseCode = "404", description = "El rider o el ítem no existen, o el rider es de otra promotora")
    public RiderResponse setFulfillment(@PathVariable UUID riderId, @PathVariable UUID lineItemId,
                                        @Valid @RequestBody SetFulfillmentRequest request) {
        return mapper.toResponse(setFulfillment.execute(riderId, security.currentUserId(), lineItemId, request.fulfillmentSource()));
    }

    @PostMapping("/{lineItemId}/substitution")
    @Operation(summary = "Proponer una alternativa", description = "Sustituye a la que hubiera.")
    @ApiResponse(responseCode = "200", description = "El rider actualizado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El rider o el ítem no existen, o el rider es de otra promotora")
    public RiderResponse proposeSubstitution(@PathVariable UUID riderId, @PathVariable UUID lineItemId,
                                             @Valid @RequestBody ProposeSubstitutionRequest request) {
        return mapper.toResponse(proposeSubstitution.execute(new ProposeSubstitutionCommand(riderId, security.currentUserId(), lineItemId,
                request.proposedAlternative(), request.proposedBy(), request.notes())));
    }

    @PostMapping("/{lineItemId}/substitution/decision")
    @Operation(summary = "Aprobar o rechazar la alternativa")
    @ApiResponse(responseCode = "200", description = "El rider actualizado")
    @ApiResponse(responseCode = "400", description = "Falta la decisión")
    @ApiResponse(responseCode = "404", description = "El rider o el ítem no existen, o el rider es de otra promotora")
    @ApiResponse(responseCode = "409", description = "No hay ninguna propuesta o ya se había decidido")
    public RiderResponse decideSubstitution(@PathVariable UUID riderId, @PathVariable UUID lineItemId,
                                            @Valid @RequestBody DecideSubstitutionRequest request) {
        return mapper.toResponse(decideSubstitution.execute(riderId, security.currentUserId(), lineItemId, request.approve()));
    }
}
