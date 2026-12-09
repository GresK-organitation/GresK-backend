package com.gresk.modules.passport.infrastructure.web;

import com.gresk.modules.passport.application.command.ConfigureEarlyAccessCommand;
import com.gresk.modules.passport.application.command.RedeemEarlyAccessCommand;
import com.gresk.modules.passport.application.dto.PassportView;
import com.gresk.modules.passport.application.usecase.ConfigureEarlyAccessService;
import com.gresk.modules.passport.application.usecase.GetPassportService;
import com.gresk.modules.passport.application.usecase.RedeemEarlyAccessService;
import com.gresk.modules.passport.application.usecase.RevokeStampService;
import com.gresk.modules.passport.infrastructure.web.dto.ConfigureEarlyAccessRequest;
import com.gresk.modules.passport.infrastructure.web.dto.PassportResponse;
import com.gresk.modules.passport.infrastructure.web.dto.RevokeStampRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Tag(name = "Passport", description = "Digital passport, stamps, cultural badges and early access")
public class PassportController {

    private final GetPassportService getPassportService;
    private final RevokeStampService revokeStampService;
    private final ConfigureEarlyAccessService configureEarlyAccessService;
    private final RedeemEarlyAccessService redeemEarlyAccessService;

    @GetMapping("/api/v1/users/me/passport")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get the authenticated user's digital passport (level, stamps and badges)")
    @ApiResponse(responseCode = "200", description = "Passport view")
    public ResponseEntity<PassportResponse> getMyPassport(@AuthenticationPrincipal String userId) {
        PassportView view = getPassportService.handle(UUID.fromString(userId));
        return ResponseEntity.ok(PassportResponseMapper.toResponse(view));
    }

    @PostMapping("/api/v1/passport/stamps/{stampId}/revoke")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Revoke a stamp (fraud/dispute handling)")
    @ApiResponse(responseCode = "204", description = "Stamp revoked")
    @ApiResponse(responseCode = "404", description = "Stamp not found")
    @ApiResponse(responseCode = "409", description = "Stamp already revoked")
    public ResponseEntity<Void> revokeStamp(@PathVariable UUID stampId, @Valid @RequestBody RevokeStampRequest request) {
        revokeStampService.handle(stampId, request.reasonCode(), request.detail());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/api/v1/events/{eventId}/early-access")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Configure early access for an event (promoter-only, requires event ownership)")
    @ApiResponse(responseCode = "204", description = "Early access configured")
    @ApiResponse(responseCode = "403", description = "Event does not belong to this promoter")
    public ResponseEntity<Void> configureEarlyAccess(
            @PathVariable UUID eventId,
            @Valid @RequestBody ConfigureEarlyAccessRequest request,
            @AuthenticationPrincipal String promoterId) {
        configureEarlyAccessService.handle(new ConfigureEarlyAccessCommand(
                UUID.fromString(promoterId), eventId, request.enabled(), request.minLevel(), request.quota()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/v1/events/{eventId}/early-access/redeem")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Redeem early access for an event using the caller's loyalty level")
    @ApiResponse(responseCode = "204", description = "Early access redeemed")
    @ApiResponse(responseCode = "403", description = "Level too low or early access disabled")
    @ApiResponse(responseCode = "404", description = "Early access not configured for this event")
    @ApiResponse(responseCode = "409", description = "Already redeemed")
    @ApiResponse(responseCode = "422", description = "Quota exhausted")
    public ResponseEntity<Void> redeemEarlyAccess(@PathVariable UUID eventId, @AuthenticationPrincipal String userId) {
        redeemEarlyAccessService.handle(new RedeemEarlyAccessCommand(UUID.fromString(userId), eventId));
        return ResponseEntity.noContent().build();
    }
}
