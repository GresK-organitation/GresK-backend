package com.gresk.modules.supplier.infrastructure.web;

import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.application.port.in.AddCatalogItemUseCase;
import com.gresk.modules.supplier.application.port.in.DeactivateSupplierUseCase;
import com.gresk.modules.supplier.application.port.in.GetSupplierUseCase;
import com.gresk.modules.supplier.application.port.in.RegisterSupplierUseCase;
import com.gresk.modules.supplier.application.port.in.SearchSuppliersUseCase;
import com.gresk.modules.supplier.domain.model.SupplierFilter;
import com.gresk.modules.supplier.infrastructure.web.dto.AddCatalogItemRequest;
import com.gresk.modules.supplier.infrastructure.web.dto.CatalogItemResponse;
import com.gresk.modules.supplier.infrastructure.web.dto.RegisterSupplierRequest;
import com.gresk.modules.supplier.infrastructure.web.dto.SupplierResponse;
import com.gresk.modules.supplier.infrastructure.web.mapper.SupplierWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/suppliers")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Proveedores", description = "El directorio de proveedores de la promotora y sus precios")
@RequiredArgsConstructor
public class SupplierController {

    private final RegisterSupplierUseCase registerSupplier;
    private final GetSupplierUseCase getSupplier;
    private final SearchSuppliersUseCase searchSuppliers;
    private final AddCatalogItemUseCase addCatalogItem;
    private final DeactivateSupplierUseCase deactivateSupplier;
    private final SupplierWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Añadir un proveedor", description = "Sin precios: se añaden después, uno a uno.")
    @ApiResponse(responseCode = "201", description = "El proveedor, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    public ResponseEntity<SupplierResponse> register(@Valid @RequestBody RegisterSupplierRequest request) {
        SupplierResponse supplier = mapper.toResponse(registerSupplier.execute(security.currentUserId(), request.toCommand()));
        return ResponseEntity.created(location(supplier.id())).body(supplier);
    }

    @GetMapping
    @Operation(summary = "Mis proveedores", description = "Por nombre, con sus precios. Los filtros se pueden combinar.")
    @ApiResponse(responseCode = "200", description = "Una página de proveedores")
    @ApiResponse(responseCode = "400", description = "Filtro o página no válidos")
    public PageResponse<SupplierResponse> search(
            @Parameter(description = "Que la tengan como especialidad") @RequestParam(required = false) SupplierCategory category,
            @Parameter(description = "Donde trabajan, sin distinguir mayúsculas") @RequestParam(required = false) String city,
            @Parameter(description = "Sin los que están de baja") @RequestParam(defaultValue = "false") boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Hasta 100") @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(searchSuppliers.execute(security.currentUserId(), new SupplierFilter(category, city, activeOnly), PageQuery.of(page, size))
                .map(mapper::toResponse));
    }

    @GetMapping("/{supplierId}")
    @Operation(summary = "Un proveedor")
    @ApiResponse(responseCode = "200", description = "El proveedor, con sus precios")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public SupplierResponse get(@PathVariable UUID supplierId) {
        return mapper.toResponse(getSupplier.execute(supplierId, security.currentUserId()));
    }

    @PostMapping("/{supplierId}/catalog-items")
    @Operation(summary = "Añadir un precio a su catálogo")
    @ApiResponse(responseCode = "201", description = "El precio, con la dirección de su proveedor en `Location`")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El proveedor no existe o es de otra promotora")
    public ResponseEntity<CatalogItemResponse> addCatalogItem(@PathVariable UUID supplierId, @Valid @RequestBody AddCatalogItemRequest request) {
        CatalogItemResponse item = mapper.toResponse(addCatalogItem.execute(supplierId, security.currentUserId(), request.details()));
        return ResponseEntity.created(location(supplierId)).body(item);
    }

    @PatchMapping("/{supplierId}/deactivate")
    @Operation(summary = "Dar de baja un proveedor", description = "Sigue en el directorio, pero ya no se le puede asignar nada en una cotización.")
    @ApiResponse(responseCode = "200", description = "El proveedor, ya de baja")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public SupplierResponse deactivate(@PathVariable UUID supplierId) {
        return mapper.toResponse(deactivateSupplier.execute(supplierId, security.currentUserId()));
    }

    private static URI location(UUID supplierId) {
        return URI.create("/api/v1/suppliers/" + supplierId);
    }
}
