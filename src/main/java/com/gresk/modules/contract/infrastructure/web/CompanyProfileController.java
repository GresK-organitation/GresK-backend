package com.gresk.modules.contract.infrastructure.web;

import com.gresk.modules.contract.application.port.in.BrandingUseCase;
import com.gresk.modules.contract.application.port.in.CompanyProfileUseCase;
import com.gresk.modules.contract.application.port.in.ListCounterpartiesUseCase;
import com.gresk.modules.contract.infrastructure.web.dto.BrandingRequest;
import com.gresk.modules.contract.infrastructure.web.dto.BrandingResponse;
import com.gresk.modules.contract.infrastructure.web.dto.CounterpartyResponse;
import com.gresk.modules.contract.infrastructure.web.dto.LogoResponse;
import com.gresk.modules.contract.infrastructure.web.dto.PartyRequest;
import com.gresk.modules.contract.infrastructure.web.dto.PartyResponse;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/** Los datos que ayudan a rellenar un contrato: los propios, la marca y las contrapartes ya usadas. */
@RestController
@RequestMapping("/api/v1/contracts")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Datos de empresa", description = "Cómo firma una promotora y con qué marca")
@RequiredArgsConstructor
public class CompanyProfileController {

    private final CompanyProfileUseCase companyProfile;
    private final BrandingUseCase branding;
    private final ListCounterpartiesUseCase listCounterparties;
    private final SecurityContextService security;

    @GetMapping("/company-profile")
    @Operation(summary = "Mis datos de empresa")
    @ApiResponse(responseCode = "200", description = "Los datos con que firma la promotora")
    @ApiResponse(responseCode = "204", description = "Aún no los ha rellenado")
    public ResponseEntity<PartyResponse> getProfile() {
        return companyProfile.find(security.currentUserId()).map(PartyResponse::of).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PutMapping("/company-profile")
    @Operation(summary = "Guardar mis datos de empresa", description = "Se sustituyen enteros. Los contratos que ya existen no cambian.")
    @ApiResponse(responseCode = "200", description = "Los datos guardados")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    public PartyResponse saveProfile(@Valid @RequestBody PartyRequest request) {
        return PartyResponse.of(companyProfile.save(security.currentUserId(), request.toParty()));
    }

    @GetMapping("/counterparties")
    @Operation(summary = "Con quién he hecho contratos", description = "Una por artista y nombre, con los datos de su último contrato. La última usada primero.")
    @ApiResponse(responseCode = "200", description = "Una página de contrapartes")
    @ApiResponse(responseCode = "400", description = "Página no válida")
    public PageResponse<CounterpartyResponse> counterparties(
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listCounterparties.execute(security.currentUserId(), PageQuery.of(page, size)).map(CounterpartyResponse::of));
    }

    @GetMapping("/branding")
    @Operation(summary = "Mi marca", description = "La que llevan los contratos nuevos.")
    @ApiResponse(responseCode = "200", description = "La marca, con el logo incrustado")
    public BrandingResponse getBranding() {
        return BrandingResponse.of(branding.find(security.currentUserId()));
    }

    @PutMapping("/branding")
    @Operation(summary = "Guardar mi marca", description = "Los contratos que ya existen conservan la suya.")
    @ApiResponse(responseCode = "200", description = "La marca guardada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    public BrandingResponse saveBranding(@Valid @RequestBody BrandingRequest request) {
        return BrandingResponse.of(branding.save(security.currentUserId(), request.accentColor(), request.footerText(),
                Boolean.TRUE.equals(request.removeLogo())));
    }

    @PostMapping(value = "/branding/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Subir mi logo", description = "Un PNG o JPG de hasta 500 KB y 4000 píxeles de lado.")
    @ApiResponse(responseCode = "200", description = "La marca, con el logo nuevo")
    @ApiResponse(responseCode = "422", description = "No es una imagen válida o es demasiado grande")
    public BrandingResponse uploadLogo(@RequestParam("file") MultipartFile file) {
        return BrandingResponse.of(branding.uploadLogo(security.currentUserId(), FileUploads.raw(file).content()));
    }

    @GetMapping("/logos/{logoId}")
    @Operation(summary = "Uno de mis logos", description = "También los anteriores: los contratos antiguos los siguen usando.")
    @ApiResponse(responseCode = "200", description = "El logo incrustado")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public LogoResponse getLogo(@PathVariable UUID logoId) {
        return LogoResponse.of(branding.getLogo(logoId, security.currentUserId()));
    }
}
