package com.gresk.modules.curation.infrastructure.web;

import com.gresk.modules.curation.application.command.AddListItemCommand;
import com.gresk.modules.curation.application.command.CreateCuratedListCommand;
import com.gresk.modules.curation.application.command.ReorderListItemsCommand;
import com.gresk.modules.curation.application.command.UpdateCuratedListCommand;
import com.gresk.modules.curation.application.port.in.AddListItemUseCase;
import com.gresk.modules.curation.application.port.in.CreateCuratedListUseCase;
import com.gresk.modules.curation.application.port.in.DeleteCuratedListUseCase;
import com.gresk.modules.curation.application.port.in.DiscoverCuratedListsUseCase;
import com.gresk.modules.curation.application.port.in.GetCuratedListUseCase;
import com.gresk.modules.curation.application.port.in.ListMyCuratedListsUseCase;
import com.gresk.modules.curation.application.port.in.RemoveListItemUseCase;
import com.gresk.modules.curation.application.port.in.ReorderListItemsUseCase;
import com.gresk.modules.curation.application.port.in.UpdateCuratedListUseCase;
import com.gresk.modules.curation.domain.model.CuratedList;
import com.gresk.modules.curation.infrastructure.web.dto.AddListItemRequest;
import com.gresk.modules.curation.infrastructure.web.dto.CreateCuratedListRequest;
import com.gresk.modules.curation.infrastructure.web.dto.CuratedListResponse;
import com.gresk.modules.curation.infrastructure.web.dto.ReorderListItemsRequest;
import com.gresk.modules.curation.infrastructure.web.dto.UpdateCuratedListRequest;
import com.gresk.modules.curation.infrastructure.web.mapper.CuratedListWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/lists")
@Tag(name = "Listas", description = "Listas de reseñas y entradas de diario, para compartir y seguir")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class CuratedListController {

    private final CreateCuratedListUseCase createList;
    private final UpdateCuratedListUseCase updateList;
    private final DeleteCuratedListUseCase deleteList;
    private final GetCuratedListUseCase getList;
    private final ListMyCuratedListsUseCase listMine;
    private final DiscoverCuratedListsUseCase discoverLists;
    private final AddListItemUseCase addItem;
    private final RemoveListItemUseCase removeItem;
    private final ReorderListItemsUseCase reorderItems;
    private final CuratedListWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Crear una lista", description = "Nace vacía y, si no se dice otra cosa, privada.")
    @ApiResponse(responseCode = "201", description = "Creada; `Location` apunta a ella")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    public ResponseEntity<CuratedListResponse> create(@Valid @RequestBody CreateCuratedListRequest request) {
        return created(createList.execute(new CreateCuratedListCommand(security.currentUserId(), request.title(), request.description(),
                request.visibility())));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cambiar el título, la descripción o quién ve una lista mía")
    @ApiResponse(responseCode = "200", description = "La lista cambiada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "No existe o no es mía")
    @ApiResponse(responseCode = "409", description = "Se ha cambiado a la vez desde otro sitio")
    public CuratedListResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateCuratedListRequest request) {
        return mapper.toResponse(updateList.execute(new UpdateCuratedListCommand(id, security.currentUserId(), request.title(),
                request.description(), request.visibility())));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Borrar una lista mía", description = "Las reseñas y las entradas que contenía no se borran.")
    @ApiResponse(responseCode = "204", description = "Borrada")
    @ApiResponse(responseCode = "404", description = "No existe o no es mía")
    public void delete(@PathVariable UUID id) {
        deleteList.execute(id, security.currentUserId());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Leer una lista", description = "Mía, o pública de otra persona. Las de una cuenta privada, solo si la sigo.")
    @ApiResponse(responseCode = "200", description = "La lista con sus elementos en orden")
    @ApiResponse(responseCode = "404", description = "No existe o no la puedo ver")
    public CuratedListResponse get(@PathVariable UUID id) {
        return mapper.toResponse(getList.execute(id, security.currentUserId()));
    }

    @GetMapping("/mine")
    @Operation(summary = "Mis listas", description = "La más nueva primero.")
    @ApiResponse(responseCode = "200", description = "Una página de listas")
    public PageResponse<CuratedListResponse> mine(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listMine.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping("/discover")
    @Operation(summary = "Descubrir listas públicas", description = "La más nueva primero. No salen las de cuentas privadas que no sigo.")
    @ApiResponse(responseCode = "200", description = "Una página de listas")
    public PageResponse<CuratedListResponse> discover(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(discoverLists.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @PostMapping("/{id}/items")
    @Operation(summary = "Añadir una reseña o una entrada del diario", description = "Va al final. Hasta 200 por lista.")
    @ApiResponse(responseCode = "201", description = "La lista entera, con el elemento nuevo; `Location` apunta a la lista")
    @ApiResponse(responseCode = "404", description = "La lista no existe o no es mía, o lo que se añade no existe o no lo puedo ver")
    @ApiResponse(responseCode = "409", description = "Ya estaba en la lista")
    @ApiResponse(responseCode = "422", description = "La lista está llena")
    public ResponseEntity<CuratedListResponse> addItem(@PathVariable UUID id, @Valid @RequestBody AddListItemRequest request) {
        return created(addItem.execute(new AddListItemCommand(id, security.currentUserId(), request.entryType(), request.entryId())));
    }

    @DeleteMapping("/{id}/items/{itemId}")
    @Operation(summary = "Quitar un elemento", description = "Los siguientes suben una posición.")
    @ApiResponse(responseCode = "200", description = "La lista sin el elemento")
    @ApiResponse(responseCode = "404", description = "La lista no existe o no es mía, o el elemento no está en ella")
    public CuratedListResponse removeItem(@PathVariable UUID id, @PathVariable UUID itemId) {
        return mapper.toResponse(removeItem.execute(id, security.currentUserId(), itemId));
    }

    @PutMapping("/{id}/items/reorder")
    @Operation(summary = "Ordenar los elementos")
    @ApiResponse(responseCode = "200", description = "La lista en el orden nuevo")
    @ApiResponse(responseCode = "404", description = "No existe o no es mía")
    @ApiResponse(responseCode = "422", description = "No están todos los elementos de la lista, o sobra alguno")
    public CuratedListResponse reorder(@PathVariable UUID id, @Valid @RequestBody ReorderListItemsRequest request) {
        return mapper.toResponse(reorderItems.execute(new ReorderListItemsCommand(id, security.currentUserId(), request.itemIds())));
    }

    private ResponseEntity<CuratedListResponse> created(CuratedList list) {
        return ResponseEntity.created(URI.create("/api/v1/lists/" + list.getId().value())).body(mapper.toResponse(list));
    }
}
