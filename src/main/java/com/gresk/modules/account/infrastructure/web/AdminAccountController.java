package com.gresk.modules.account.infrastructure.web;

import com.gresk.modules.account.application.port.in.ActivateAccountUseCase;
import com.gresk.modules.account.application.port.in.ListAccountsForAdminUseCase;
import com.gresk.modules.account.application.port.in.SuspendAccountUseCase;
import com.gresk.modules.account.application.query.ListAccountsQuery;
import com.gresk.modules.account.infrastructure.web.dto.AccountSummaryResponse;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Administración de cuentas", description = "Aprobar, suspender y listar cuentas. Solo administradores")
@RequiredArgsConstructor
public class AdminAccountController {

    private final ActivateAccountUseCase activateAccount;
    private final SuspendAccountUseCase suspendAccount;
    private final ListAccountsForAdminUseCase listAccounts;

    /** Dos rutas para lo mismo: el panel usa {@code /promoter/{id}/active} y {@code /account/{id}/approve} es la original. */
    @PatchMapping({"/account/{id}/approve", "/promoter/{id}/active"})
    @Operation(summary = "Aprobar o reactivar una cuenta", description = "Las dos rutas hacen lo mismo.")
    @ApiResponse(responseCode = "204", description = "Cuenta activa")
    @ApiResponse(responseCode = "404", description = "La cuenta no existe")
    @ApiResponse(responseCode = "409", description = "Ya estaba activa")
    public ResponseEntity<Void> activate(@PathVariable UUID id) {
        activateAccount.execute(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/account/{id}/suspend")
    @Operation(summary = "Suspender una cuenta activa", description = "También cierra todas sus sesiones.")
    @ApiResponse(responseCode = "204", description = "Cuenta suspendida")
    @ApiResponse(responseCode = "404", description = "La cuenta no existe")
    @ApiResponse(responseCode = "409", description = "No estaba activa")
    public ResponseEntity<Void> suspend(@PathVariable UUID id) {
        suspendAccount.execute(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/promoters")
    @Operation(summary = "Listar promotoras", description = "De la más nueva a la más antigua, 20 por página y 100 como máximo.")
    @ApiResponse(responseCode = "200", description = "Página de promotoras")
    @ApiResponse(responseCode = "400", description = "Estado o página no válidos")
    public PageResponse<AccountSummaryResponse> promoters(@RequestParam(required = false) String city,
                                                          @RequestParam(required = false) String status,
                                                          @RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listAccounts.promoters(new ListAccountsQuery(city, status, PageQuery.of(page, size)))
                .map(AccountSummaryResponse::from));
    }

    @GetMapping("/users")
    @Operation(summary = "Listar fans", description = "Del más nuevo al más antiguo, 20 por página y 100 como máximo.")
    @ApiResponse(responseCode = "200", description = "Página de fans")
    @ApiResponse(responseCode = "400", description = "Estado o página no válidos")
    public PageResponse<AccountSummaryResponse> users(@RequestParam(required = false) String city,
                                                      @RequestParam(required = false) String status,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(listAccounts.users(new ListAccountsQuery(city, status, PageQuery.of(page, size)))
                .map(AccountSummaryResponse::from));
    }
}
