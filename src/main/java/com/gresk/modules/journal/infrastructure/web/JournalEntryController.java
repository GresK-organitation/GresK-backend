package com.gresk.modules.journal.infrastructure.web;

import com.gresk.modules.journal.application.command.AddJournalMediaCommand;
import com.gresk.modules.journal.application.port.in.AddJournalMediaUseCase;
import com.gresk.modules.journal.application.port.in.CreateJournalEntryUseCase;
import com.gresk.modules.journal.application.port.in.DeleteJournalEntryUseCase;
import com.gresk.modules.journal.application.port.in.GetJournalEntryUseCase;
import com.gresk.modules.journal.application.port.in.GetSuggestedRatingCriteriaUseCase;
import com.gresk.modules.journal.application.port.in.ImportJournalEntriesUseCase;
import com.gresk.modules.journal.application.port.in.ListMyJournalEntriesUseCase;
import com.gresk.modules.journal.application.port.in.RemoveJournalMediaUseCase;
import com.gresk.modules.journal.application.port.in.UpdateJournalEntryUseCase;
import com.gresk.modules.journal.application.query.ListMyJournalEntriesQuery;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.model.JournalEntrySource;
import com.gresk.modules.journal.domain.model.JournalMediaType;
import com.gresk.modules.journal.infrastructure.web.dto.BulkCreateJournalEntriesRequest;
import com.gresk.modules.journal.infrastructure.web.dto.BulkCreateResultResponse;
import com.gresk.modules.journal.infrastructure.web.dto.CreateJournalEntryRequest;
import com.gresk.modules.journal.infrastructure.web.dto.JournalEntryResponse;
import com.gresk.modules.journal.infrastructure.web.dto.SuggestedCriteriaResponse;
import com.gresk.modules.journal.infrastructure.web.dto.UpdateJournalEntryRequest;
import com.gresk.modules.journal.infrastructure.web.mapper.JournalWebMapper;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.FileUploads;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/journal")
@Tag(name = "Diario", description = "Mi diario de conciertos, con o sin entrada comprada")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class JournalEntryController {

    private static final String ENTRIES = "/api/v1/journal/entries/";

    private final CreateJournalEntryUseCase createEntry;
    private final ImportJournalEntriesUseCase importEntries;
    private final UpdateJournalEntryUseCase updateEntry;
    private final DeleteJournalEntryUseCase deleteEntry;
    private final GetJournalEntryUseCase getEntry;
    private final ListMyJournalEntriesUseCase listMine;
    private final AddJournalMediaUseCase addMedia;
    private final RemoveJournalMediaUseCase removeMedia;
    private final GetSuggestedRatingCriteriaUseCase suggestCriteria;
    private final JournalWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/entries")
    @Operation(summary = "Escribir una entrada", description = "Solo hacen falta el artista y la fecha, aunque sea aproximada.")
    @ApiResponse(responseCode = "201", description = "Guardada; `Location` apunta a ella")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "422", description = "Falta el artista, la fecha es futura o no existe el artista o el evento enlazado")
    public ResponseEntity<JournalEntryResponse> create(@Valid @RequestBody CreateJournalEntryRequest request) {
        return created(createEntry.execute(request.toCommand(security.currentUserId(), JournalEntrySource.MANUAL)));
    }

    @PostMapping("/entries/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Importar conciertos antiguos", description = "Hasta 100. Las que fallan no impiden guardar las demás.")
    @ApiResponse(responseCode = "201", description = "Las guardadas y las que han fallado, con el motivo")
    @ApiResponse(responseCode = "400", description = "Datos no válidos: no se guarda ninguna")
    public BulkCreateResultResponse importAll(@Valid @RequestBody BulkCreateJournalEntriesRequest request) {
        UUID me = security.currentUserId();
        return mapper.toResponse(importEntries.execute(
                request.entries().stream().map(entry -> entry.toCommand(me, JournalEntrySource.BULK_IMPORT)).toList()));
    }

    @PutMapping("/entries/{id}")
    @Operation(summary = "Corregir una entrada mía", description = "Sustituye todo el contenido. Las fotos y los vídeos no cambian.")
    @ApiResponse(responseCode = "200", description = "La entrada corregida")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o no es mía")
    @ApiResponse(responseCode = "409", description = "Se ha cambiado a la vez desde otro sitio")
    @ApiResponse(responseCode = "422", description = "Falta el artista, la fecha es futura o no existe el artista o el evento enlazado")
    public JournalEntryResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateJournalEntryRequest request) {
        return mapper.toResponse(updateEntry.execute(request.toCommand(id, security.currentUserId())));
    }

    @DeleteMapping("/entries/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Borrar una entrada mía, con sus fotos y vídeos")
    @ApiResponse(responseCode = "204", description = "Borrada")
    @ApiResponse(responseCode = "404", description = "No existe o no es mía")
    public void delete(@PathVariable UUID id) {
        deleteEntry.execute(id, security.currentUserId());
    }

    @GetMapping("/entries/{id}")
    @Operation(summary = "Leer una entrada", description = "Mía, o pública de otra persona. Las de una cuenta privada, solo si la sigo.")
    @ApiResponse(responseCode = "200", description = "La entrada")
    @ApiResponse(responseCode = "404", description = "No existe o no la puedo ver")
    public JournalEntryResponse get(@PathVariable UUID id) {
        return mapper.toResponse(getEntry.execute(id, security.currentUserId()));
    }

    @GetMapping("/entries/mine")
    @Operation(summary = "Mi diario", description = "Por la fecha del concierto, el más reciente primero.")
    @ApiResponse(responseCode = "200", description = "Una página de entradas")
    public PageResponse<JournalEntryResponse> mine(@RequestParam(required = false) UUID artistId, @RequestParam(required = false) MusicGenre genre,
                                                   @RequestParam(required = false) LocalDate dateFrom,
                                                   @RequestParam(required = false) LocalDate dateTo,
                                                   @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listMine.execute(new ListMyJournalEntriesQuery(security.currentUserId(), artistId, genre, dateFrom, dateTo,
                PageQuery.of(page, size))).map(mapper::toResponse));
    }

    @PostMapping(value = "/entries/{id}/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Añadir una foto o un vídeo", description = "Hasta 10 fotos y 5 vídeos de 15 segundos por entrada.")
    @ApiResponse(responseCode = "200", description = "La entrada con lo que se ha añadido")
    @ApiResponse(responseCode = "404", description = "No existe o no es mía")
    @ApiResponse(responseCode = "413", description = "El archivo es demasiado grande")
    @ApiResponse(responseCode = "422", description = "No es una foto o un vídeo, dura demasiado o ya no caben más")
    @ApiResponse(responseCode = "502", description = "El almacén de archivos no responde")
    public ResponseEntity<JournalEntryResponse> addMedia(@PathVariable UUID id, @RequestParam JournalMediaType mediaType,
                                                         @RequestParam MultipartFile file) {
        FileUpload upload = mediaType == JournalMediaType.PHOTO ? FileUploads.photo(file) : FileUploads.video(file);
        return ResponseEntity.ok(mapper.toResponse(addMedia.execute(new AddJournalMediaCommand(id, security.currentUserId(), mediaType, upload))));
    }

    @DeleteMapping("/entries/{id}/media/{mediaId}")
    @Operation(summary = "Quitar una foto o un vídeo", description = "No falla si ya no estaba.")
    @ApiResponse(responseCode = "200", description = "La entrada sin ella")
    @ApiResponse(responseCode = "404", description = "La entrada no existe o no es mía")
    public JournalEntryResponse removeMedia(@PathVariable UUID id, @PathVariable UUID mediaId) {
        removeMedia.execute(id, security.currentUserId(), mediaId);
        return get(id);
    }

    @GetMapping("/rating-templates")
    @Operation(summary = "Criterios sugeridos para valorar", description = "Dependen del género. Solo rellenan el formulario.")
    @ApiResponse(responseCode = "200", description = "Las sugerencias")
    public SuggestedCriteriaResponse ratingTemplates(@RequestParam(required = false) MusicGenre genre) {
        return new SuggestedCriteriaResponse(suggestCriteria.execute(genre));
    }

    private ResponseEntity<JournalEntryResponse> created(JournalEntry entry) {
        return ResponseEntity.created(URI.create(ENTRIES + entry.getId().value())).body(mapper.toResponse(entry));
    }
}
