package com.gresk.modules.contract.infrastructure.web;

import com.gresk.modules.contract.application.port.in.GetPublicContractUseCase;
import com.gresk.modules.contract.infrastructure.web.dto.PublicContractResponse;
import com.gresk.modules.contract.infrastructure.web.mapper.ContractWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/contracts/public")
@Tag(name = "Contratos compartidos", description = "Lo que ve quien abre el enlace de un contrato, sin cuenta")
@RequiredArgsConstructor
public class PublicContractController {

    private final GetPublicContractUseCase getPublicContract;
    private final ContractWebMapper mapper;

    @GetMapping("/{shareToken}")
    @Operation(summary = "Ver un contrato compartido", description = "Sin correos ni identificadores internos. Cuenta la visita.")
    @ApiResponse(responseCode = "200", description = "El contrato")
    @ApiResponse(responseCode = "404", description = "El enlace no existe, ha caducado o se ha revocado, o el contrato está en borrador o cancelado")
    public PublicContractResponse get(@PathVariable String shareToken) {
        return mapper.toPublicResponse(getPublicContract.execute(shareToken));
    }
}
