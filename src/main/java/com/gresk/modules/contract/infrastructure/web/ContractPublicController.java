package com.gresk.modules.contract.infrastructure.web;

import com.gresk.modules.contract.infrastructure.pdf.ContractAssets;
import com.gresk.modules.contract.application.usecase.GetPublicContractUseCase;
import com.gresk.modules.contract.infrastructure.web.dto.PublicContractResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/contracts")
@RequiredArgsConstructor
public class ContractPublicController {

    private final GetPublicContractUseCase getPublicUseCase;
    private final ContractResponseMapper  mapper;
    private final ContractAssets assets;

    @GetMapping("/public/{shareToken}")
    public ResponseEntity<PublicContractResponse> getPublic(@PathVariable String shareToken) {
        var contract = getPublicUseCase.execute(shareToken);
        var look = assets.forContract(contract);
        return ResponseEntity.ok(mapper.toPublicResponse(contract, look.artistName(),
                look.logo() == null ? null : ContractAssistController.dataUrl(look.logo())));
    }
}
