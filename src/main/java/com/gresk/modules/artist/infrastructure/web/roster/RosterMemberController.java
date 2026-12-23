package com.gresk.modules.artist.infrastructure.web.roster;

import com.gresk.modules.artist.application.command.roster.AddRosterMemberCommand;
import com.gresk.modules.artist.application.command.roster.UpdateRosterMemberCommand;
import com.gresk.modules.artist.application.port.in.roster.AddRosterMemberUseCase;
import com.gresk.modules.artist.application.port.in.roster.DeactivateRosterMemberUseCase;
import com.gresk.modules.artist.application.port.in.roster.ListRosterMembersUseCase;
import com.gresk.modules.artist.application.port.in.roster.UpdateRosterMemberUseCase;
import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.infrastructure.web.dto.roster.AddRosterMemberRequest;
import com.gresk.modules.artist.infrastructure.web.dto.roster.RosterMemberResponse;
import com.gresk.modules.artist.infrastructure.web.dto.roster.UpdateRosterMemberRequest;
import com.gresk.modules.artist.infrastructure.web.mapper.roster.RosterMemberWebMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/artists/{artistId}/roster")
@RequiredArgsConstructor
public class RosterMemberController {

    private final AddRosterMemberUseCase         addUseCase;
    private final UpdateRosterMemberUseCase      updateUseCase;
    private final ListRosterMembersUseCase       listUseCase;
    private final DeactivateRosterMemberUseCase  deactivateUseCase;
    private final RosterMemberWebMapper  mapper;

    @PostMapping
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<RosterMemberResponse> add(
            @PathVariable String artistId,
            @RequestBody @Valid AddRosterMemberRequest request,
            @AuthenticationPrincipal String promoterId) {

        RosterMember member = addUseCase.execute(new AddRosterMemberCommand(
                artistId, promoterId, request.name(), request.role(), request.phone(), request.email(),
                request.billingLegalName(), request.billingTaxId(), request.billingAddress(),
                request.billingIban(), request.primary()));

        return ResponseEntity
                .created(URI.create("/api/v1/artists/" + artistId + "/roster/" + member.getId().value()))
                .body(mapper.toResponse(member));
    }

    @GetMapping
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<List<RosterMemberResponse>> list(
            @PathVariable String artistId,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(listUseCase.execute(artistId, promoterId).stream()
                .map(mapper::toResponse).toList());
    }

    @PutMapping("/{rosterMemberId}")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<RosterMemberResponse> update(
            @PathVariable String artistId,
            @PathVariable String rosterMemberId,
            @RequestBody @Valid UpdateRosterMemberRequest request,
            @AuthenticationPrincipal String promoterId) {

        RosterMember member = updateUseCase.execute(new UpdateRosterMemberCommand(
                rosterMemberId, promoterId, request.name(), request.role(), request.phone(), request.email(),
                request.billingLegalName(), request.billingTaxId(), request.billingAddress(),
                request.billingIban(), request.primary(), request.active()));

        return ResponseEntity.ok(mapper.toResponse(member));
    }

    @PostMapping("/{rosterMemberId}/deactivate")
    @PreAuthorize("hasRole('PROMOTER')")
    public ResponseEntity<RosterMemberResponse> deactivate(
            @PathVariable String artistId,
            @PathVariable String rosterMemberId,
            @AuthenticationPrincipal String promoterId) {
        return ResponseEntity.ok(mapper.toResponse(deactivateUseCase.execute(rosterMemberId, promoterId)));
    }
}
