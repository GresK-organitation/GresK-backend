package com.gresk.modules.contract.infrastructure.web;

import com.gresk.shared.domain.exception.BusinessRuleException;
import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.contract.domain.port.out.BrandingRepositoryPort;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.port.out.CompanyProfileRepositoryPort;
import com.gresk.modules.contract.domain.port.out.ContractRepositoryPort;
import com.gresk.modules.contract.infrastructure.web.dto.ContractPartyRequest;
import com.gresk.modules.contract.infrastructure.web.dto.ContractResponse;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/** Lo que ayuda a rellenar un contrato: los datos propios y las contrapartes ya usadas. */
@RestController
@RequestMapping("/api/v1/contracts")
@RequiredArgsConstructor
public class ContractAssistController {

    private final CompanyProfileRepositoryPort companyProfiles;
    private final ContractRepositoryPort       contracts;
    private final BrandingRepositoryPort       brandings;

    private static final int MAX_LOGO_BYTES = 500 * 1024;

    public record BrandingRequest(String accentColor, String footerText, Boolean removeLogo) {}
    public record BrandingResponse(UUID logoId, String accentColor, String footerText, String logoDataUrl) {}

    @GetMapping("/branding")
    @PreAuthorize("hasRole('PROMOTER')")
    public BrandingResponse branding(@AuthenticationPrincipal String promoterId) {
        return toResponse(brandings.branding(PromoterId.of(promoterId)));
    }

    @PutMapping("/branding")
    @PreAuthorize("hasRole('PROMOTER')")
    public BrandingResponse saveBranding(@RequestBody BrandingRequest r, @AuthenticationPrincipal String promoterId) {
        PromoterId pid = PromoterId.of(promoterId);
        String footer = blank(r.footerText());
        if (footer != null && footer.length() > 500) throw new BusinessRuleException("INVALID_CONTRACT_BRANDING", "El pie admite hasta 500 caracteres");
        UUID logo = Boolean.TRUE.equals(r.removeLogo()) ? null : brandings.branding(pid).logoId();
        return toResponse(brandings.save(pid, new CompanyBranding(logo, ContractLayout.color(r.accentColor()), footer)));
    }

    @PostMapping(value = "/branding/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROMOTER')")
    public BrandingResponse uploadLogo(@RequestParam("file") MultipartFile file,
                                       @AuthenticationPrincipal String promoterId) throws IOException {
        if (file.getSize() > MAX_LOGO_BYTES) throw new BusinessRuleException("INVALID_CONTRACT_BRANDING", "El logo no puede pesar más de 500 KB");
        byte[] content = file.getBytes();
        String type = imageType(content);
        // Que además se pueda leer: así el PDF no falla más adelante por un fichero corrupto.
        if (type == null || ImageIO.read(new ByteArrayInputStream(content)) == null) {
            throw new BusinessRuleException("INVALID_CONTRACT_BRANDING", "El logo tiene que ser una imagen PNG o JPG");
        }
        PromoterId pid = PromoterId.of(promoterId);
        CompanyBranding current = brandings.branding(pid);
        UUID logo = brandings.saveLogo(pid, content, type);
        return toResponse(brandings.save(pid, new CompanyBranding(logo, current.accentColor(), current.footerText())));
    }

    @GetMapping("/logos/{logoId}")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<Map<String, String>> logo(@PathVariable UUID logoId, @AuthenticationPrincipal String promoterId) {
        return brandings.logo(logoId)
                .filter(l -> l.promoterId().equals(UUID.fromString(promoterId)))
                .map(l -> ResponseEntity.ok(Map.of("dataUrl", dataUrl(l))))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private BrandingResponse toResponse(CompanyBranding b) {
        String url = b.logoId() == null ? null : brandings.logo(b.logoId()).map(ContractAssistController::dataUrl).orElse(null);
        return new BrandingResponse(b.logoId(), b.accentColor(), b.footerText(), url);
    }

    static String dataUrl(Logo logo) {
        return "data:" + logo.contentType() + ";base64," + Base64.getEncoder().encodeToString(logo.content());
    }

    private static String imageType(byte[] c) {
        if (c.length > 8 && (c[0] & 0xFF) == 0x89 && c[1] == 'P' && c[2] == 'N' && c[3] == 'G') return "image/png";
        if (c.length > 3 && (c[0] & 0xFF) == 0xFF && (c[1] & 0xFF) == 0xD8 && (c[2] & 0xFF) == 0xFF) return "image/jpeg";
        return null;
    }

    public record CounterpartyResponse(UUID artistId, ContractResponse.PartyResponse party) {}

    @GetMapping("/company-profile")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse.PartyResponse> companyProfile(@AuthenticationPrincipal String promoterId) {
        return companyProfiles.find(PromoterId.of(promoterId))
                .map(p -> ResponseEntity.ok(toResponse(p)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PutMapping("/company-profile")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<ContractResponse.PartyResponse> saveCompanyProfile(
            @RequestBody ContractPartyRequest r, @AuthenticationPrincipal String promoterId) {
        ContractParty profile = new ContractParty(blank(r.name()), blank(r.taxId()), blank(r.address()),
                blank(r.signatoryName()), blank(r.signatoryRole()), blank(r.email()),
                r.country() == null || r.country().isBlank() ? null : r.country().trim().toUpperCase(Locale.ROOT),
                r.taxResident() == null || r.taxResident());
        if (profile.country() != null && profile.country().length() != 2) {
            throw new BusinessRuleException("INVALID_CONTRACT_BRANDING", "El país se indica con dos letras (por ejemplo, ES)");
        }
        return ResponseEntity.ok(toResponse(companyProfiles.save(PromoterId.of(promoterId), profile)));
    }

    /** Una entrada por artista y nombre de contraparte, con sus datos más recientes. */
    @GetMapping("/counterparties")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<List<CounterpartyResponse>> counterparties(@AuthenticationPrincipal String promoterId) {
        Map<String, CounterpartyResponse> latest = new LinkedHashMap<>();
        contracts.findByPromoterId(PromoterId.of(promoterId)).stream()
                .filter(c -> c.getPartyB() != null && c.getPartyB().name() != null)
                .sorted(Comparator.comparing(Contract::getUpdatedAt).reversed())
                .forEach(c -> latest.putIfAbsent(
                        c.getLinkedArtistId() + "|" + c.getPartyB().name().trim().toLowerCase(Locale.ROOT),
                        new CounterpartyResponse(c.getLinkedArtistId(), toResponse(c.getPartyB()))));
        return ResponseEntity.ok(List.copyOf(latest.values()));
    }

    private static ContractResponse.PartyResponse toResponse(ContractParty p) {
        return new ContractResponse.PartyResponse(p.name(), p.taxId(), p.address(), p.signatoryName(),
                p.signatoryRole(), p.email(), p.country(), p.taxResident());
    }

    private static String blank(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
