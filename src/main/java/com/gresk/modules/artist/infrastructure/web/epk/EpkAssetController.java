package com.gresk.modules.artist.infrastructure.web.epk;

import com.gresk.modules.artist.application.command.epk.AddEpkAssetVersionCommand;
import com.gresk.modules.artist.application.port.in.epk.AddEpkAssetVersionUseCase;
import com.gresk.modules.artist.application.port.in.epk.ArchiveEpkAssetUseCase;
import com.gresk.modules.artist.application.port.in.epk.GenerateEpkShareLinkUseCase;
import com.gresk.modules.artist.application.port.in.epk.ListEpkAssetsUseCase;
import com.gresk.modules.artist.application.port.in.epk.RevokeEpkShareLinkUseCase;
import com.gresk.modules.artist.application.port.in.epk.UploadEpkAssetUseCase;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.infrastructure.web.dto.epk.EpkAssetResponse;
import com.gresk.modules.artist.infrastructure.web.dto.epk.EpkShareLinkResponse;
import com.gresk.modules.artist.infrastructure.web.dto.epk.GenerateEpkShareLinkRequest;
import com.gresk.modules.artist.infrastructure.web.dto.epk.UploadEpkAssetRequest;
import com.gresk.modules.artist.infrastructure.web.mapper.epk.EpkWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.FileUploads;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Tag(name = "EPK de artistas", description = "Materiales de prensa de un artista y sus enlaces públicos de descarga")
@RestController
@RequestMapping("/api/v1/artists/{artistId}/epk")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PROMOTER')")
public class EpkAssetController {

    private static final String NOT_MINE = "El artista o el material no existe o no es mío";

    private final UploadEpkAssetUseCase uploadAsset;
    private final AddEpkAssetVersionUseCase addVersion;
    private final ListEpkAssetsUseCase listAssets;
    private final ArchiveEpkAssetUseCase archiveAsset;
    private final GenerateEpkShareLinkUseCase generateShareLink;
    private final RevokeEpkShareLinkUseCase revokeShareLink;
    private final EpkWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Subir un material", description = "El contenido del fichero tiene que corresponder a su extensión.")
    @ApiResponse(responseCode = "201", description = "Subido, con su primera versión")
    @ApiResponse(responseCode = "400", description = "Falta algún dato o no es válido")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    @ApiResponse(responseCode = "422", description = "Ese tipo de fichero no se admite")
    public ResponseEntity<EpkAssetResponse> upload(@PathVariable UUID artistId, @RequestPart("data") @Valid UploadEpkAssetRequest request,
                                                   @RequestPart("file") MultipartFile file) {
        EpkAsset asset = uploadAsset.execute(request.toCommand(artistId, security.currentUserId(), FileUploads.document(file)));
        return created(artistId, asset);
    }

    @PostMapping(value = "/{epkAssetId}/versions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Subir otra versión de un material", description = "Las versiones anteriores se conservan.")
    @ApiResponse(responseCode = "201", description = "El material con la versión nueva")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    @ApiResponse(responseCode = "409", description = "El material está archivado")
    @ApiResponse(responseCode = "422", description = "Ese tipo de fichero no se admite")
    public ResponseEntity<EpkAssetResponse> addVersion(@PathVariable UUID artistId, @PathVariable UUID epkAssetId,
                                                       @RequestPart("file") MultipartFile file) {
        return created(artistId, addVersion.execute(
                new AddEpkAssetVersionCommand(artistId, epkAssetId, security.currentUserId(), FileUploads.document(file))));
    }

    @GetMapping
    @Operation(summary = "Ver los materiales de un artista", description = "Archivados incluidos, del más antiguo al más reciente.")
    @ApiResponse(responseCode = "200", description = "Los materiales, vacío si no tiene")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    public List<EpkAssetResponse> list(@PathVariable UUID artistId) {
        return listAssets.execute(artistId, security.currentUserId()).stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/{epkAssetId}/archive")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Archivar un material", description = "Deja de admitir versiones. Sus enlaces siguen funcionando.")
    @ApiResponse(responseCode = "204", description = "Archivado")
    @ApiResponse(responseCode = "404", description = NOT_MINE)
    public void archive(@PathVariable UUID artistId, @PathVariable UUID epkAssetId) {
        archiveAsset.execute(artistId, epkAssetId, security.currentUserId());
    }

    @PostMapping("/{epkAssetId}/share-link")
    @Operation(summary = "Crear un enlace público de descarga")
    @ApiResponse(responseCode = "201", description = "Creado; la dirección para compartir va en publicUrl")
    @ApiResponse(responseCode = "400", description = "La duración o el máximo de descargas no son válidos")
    @ApiResponse(responseCode = "404", description = "El artista, el material o la versión no existe o no es mío")
    public ResponseEntity<EpkShareLinkResponse> generateShareLink(@PathVariable UUID artistId, @PathVariable UUID epkAssetId,
                                                                  @RequestBody @Valid GenerateEpkShareLinkRequest request) {
        EpkShareLinkResponse link = mapper.toResponse(
                generateShareLink.execute(request.toCommand(artistId, epkAssetId, security.currentUserId())));
        return ResponseEntity.created(URI.create(link.publicUrl())).body(link);
    }

    @PostMapping("/share-link/{shareLinkId}/revoke")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Retirar un enlace público")
    @ApiResponse(responseCode = "204", description = "Retirado: quien lo abra recibe un 410")
    @ApiResponse(responseCode = "404", description = "El artista o el enlace no existe o no es mío")
    public void revokeShareLink(@PathVariable UUID artistId, @PathVariable UUID shareLinkId) {
        revokeShareLink.execute(artistId, shareLinkId, security.currentUserId());
    }

    private ResponseEntity<EpkAssetResponse> created(UUID artistId, EpkAsset asset) {
        return ResponseEntity.created(URI.create("/api/v1/artists/" + artistId + "/epk/" + asset.getId().value()))
                .body(mapper.toResponse(asset));
    }
}
