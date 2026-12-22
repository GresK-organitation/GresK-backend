package com.gresk.modules.promoter.infrastructure.web;

import com.gresk.shared.infrastructure.web.FileUploads;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.modules.promoter.application.command.UpdatePromoterProfileCommand;
import com.gresk.modules.promoter.application.dto.CityDemandLeadDTO;
import com.gresk.modules.promoter.application.dto.PromoterDashboardDTO;
import com.gresk.modules.promoter.application.dto.PromoterEventDTO;
import com.gresk.modules.promoter.application.dto.RecentArtistDTO;
import com.gresk.modules.promoter.application.port.in.GetBringThemBoardPort;
import com.gresk.modules.promoter.application.port.in.GetPromoterByAccountIdPort;
import com.gresk.modules.promoter.application.port.in.GetPromoterDashboardPort;
import com.gresk.modules.promoter.application.port.in.GetPromoterEventsPort;
import com.gresk.modules.promoter.application.port.in.GetRecentArtistsPort;
import com.gresk.modules.promoter.application.port.in.UpdatePromoterLogoPort;
import com.gresk.modules.promoter.application.port.in.UpdatePromoterProfilePort;
import com.gresk.modules.promoter.application.query.BringThemBoardQuery;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/promoters")
@PreAuthorize("hasRole('PROMOTER')")
@RequiredArgsConstructor
public class PromoterController {

    private final GetPromoterByAccountIdPort getByAccountIdUseCase;
    private final GetPromoterDashboardPort getDashboardUseCase;
    private final GetPromoterEventsPort getEventsUseCase;
    private final GetRecentArtistsPort getRecentArtistsUseCase;
    private final GetBringThemBoardPort getBringThemBoardUseCase;
    private final UpdatePromoterProfilePort updateUseCase;
    private final UpdatePromoterLogoPort updateLogoUseCase;
    private final SecurityContextService securityContextService;

    @GetMapping("/me")
    public ResponseEntity<PromoterResponse> getMe() {
        UUID accountId = securityContextService.currentUserId();
        return ResponseEntity.ok(PromoterResponse.from(getByAccountIdUseCase.execute(accountId)));
    }

    @GetMapping("/me/dashboard")
    public ResponseEntity<PromoterDashboardDTO> getDashboard() {
        UUID accountId = securityContextService.currentUserId();
        return ResponseEntity.ok(getDashboardUseCase.execute(accountId));
    }

    @GetMapping("/me/events")
    public ResponseEntity<List<PromoterEventDTO>> getMyEvents() {
        UUID accountId = securityContextService.currentUserId();
        return ResponseEntity.ok(getEventsUseCase.execute(accountId));
    }

    @GetMapping("/me/artists/recent")
    public ResponseEntity<List<RecentArtistDTO>> getRecentArtists() {
        UUID accountId = securityContextService.currentUserId();
        return ResponseEntity.ok(getRecentArtistsUseCase.execute(accountId));
    }

    @GetMapping("/me/bring-them/demand")
    public ResponseEntity<List<CityDemandLeadDTO>> getBringThemDemand(
            @RequestParam(required = false) String citySlug,
            @RequestParam(required = false, defaultValue = "1") int minVotes,
            @RequestParam(required = false, defaultValue = "20") int limit) {
        UUID accountId = securityContextService.currentUserId();
        return ResponseEntity.ok(getBringThemBoardUseCase.execute(
                new BringThemBoardQuery(accountId, citySlug, minVotes, limit)));
    }

    @PutMapping("/me")
    public ResponseEntity<Void> updateMe(@Valid @RequestBody UpdatePromoterProfileRequest request) {
        UUID accountId = securityContextService.currentUserId();
        UpdatePromoterProfileCommand command = new UpdatePromoterProfileCommand(
                accountId.toString(),
                request.name(),
                request.address(),
                request.city(),
                request.country(),
                request.description(),
                request.musicalGenres()
        );
        updateUseCase.execute(command);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping(value = "/me/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> updateLogo(@RequestPart("file") MultipartFile file) {
        UUID accountId = securityContextService.currentUserId();
        updateLogoUseCase.execute(accountId, FileUploads.profileImage(file));
        return ResponseEntity.noContent().build();
    }
}
