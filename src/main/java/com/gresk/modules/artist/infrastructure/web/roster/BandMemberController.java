package com.gresk.modules.artist.infrastructure.web.roster;

import com.gresk.modules.artist.application.port.in.roster.AddBandMemberUseCase;
import com.gresk.modules.artist.application.port.in.roster.ListBandMembersUseCase;
import com.gresk.modules.artist.application.port.in.roster.UpdateBandMemberDocumentUseCase;
import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.infrastructure.web.dto.roster.AddBandMemberRequest;
import com.gresk.modules.artist.infrastructure.web.dto.roster.BandMemberResponse;
import com.gresk.modules.artist.infrastructure.web.dto.roster.UpdateBandMemberDocumentRequest;
import com.gresk.modules.artist.infrastructure.web.mapper.roster.RosterWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Tag(name = "Músicos de un artista", description = "Los miembros de la banda y su documentación para viajar")
@RestController
@RequestMapping("/api/v1/artists/{artistId}/band-members")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
public class BandMemberController {

    private static final String NOT_MINE = "El artista no existe o no es mío";

    private final AddBandMemberUseCase addMember;
    private final ListBandMembersUseCase listMembers;
    private final UpdateBandMemberDocumentUseCase updateDocument;
    private final RosterWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Añadir un músico")
    @ApiResponse(responseCode = "201", description = "Añadido, todavía sin documentos")
    @ApiResponse(responseCode = "400", description = "Falta el nombre o algún dato es demasiado largo")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    public ResponseEntity<BandMemberResponse> add(@PathVariable UUID artistId, @RequestBody @Valid AddBandMemberRequest request) {
        BandMember member = addMember.execute(request.toCommand(artistId, security.currentUserId()));
        return ResponseEntity.created(URI.create("/api/v1/artists/" + artistId + "/band-members/" + member.getId().value()))
                .body(mapper.toResponse(member));
    }

    @GetMapping
    @Operation(summary = "Ver los músicos", description = "Con su documentación, que solo ve la promotora del artista.")
    @ApiResponse(responseCode = "200", description = "Los músicos, vacío si no hay")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    public List<BandMemberResponse> list(@PathVariable UUID artistId) {
        return listMembers.execute(artistId, security.currentUserId()).stream().map(mapper::toResponse).toList();
    }

    @PutMapping("/{bandMemberId}/documents")
    @Operation(summary = "Añadir o renovar un documento", description = "Sustituye al que tuviera del mismo tipo.")
    @ApiResponse(responseCode = "200", description = "El músico con el documento al día")
    @ApiResponse(responseCode = "400", description = "Falta algún dato o el tipo no existe")
    @ApiResponse(responseCode = "404", description = "El artista o el músico no existe o no es mío")
    public BandMemberResponse updateDocument(@PathVariable UUID artistId, @PathVariable UUID bandMemberId,
                                             @RequestBody @Valid UpdateBandMemberDocumentRequest request) {
        return mapper.toResponse(updateDocument.execute(request.toCommand(artistId, bandMemberId, security.currentUserId())));
    }
}
