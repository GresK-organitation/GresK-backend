package com.gresk.modules.agenda.infrastructure.web;

import com.gresk.modules.agenda.application.command.CompleteCalendarConnectionCommand;
import com.gresk.modules.agenda.application.dto.SyncResult;
import com.gresk.modules.agenda.application.port.in.CompleteCalendarConnectionUseCase;
import com.gresk.modules.agenda.application.port.in.DisconnectCalendarUseCase;
import com.gresk.modules.agenda.application.port.in.GetCalendarAuthorizationUrlUseCase;
import com.gresk.modules.agenda.application.port.in.ListCalendarAccountsUseCase;
import com.gresk.modules.agenda.application.port.in.SyncCalendarUseCase;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.infrastructure.web.dto.AuthorizationUrlResponse;
import com.gresk.modules.agenda.infrastructure.web.dto.CalendarSyncAccountResponse;
import com.gresk.modules.agenda.infrastructure.web.dto.SyncResultResponse;
import com.gresk.modules.agenda.infrastructure.web.mapper.CalendarSyncWebMapper;
import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/agenda/calendar-sync")
@Tag(name = "Calendarios conectados", description = "Google Calendar y Outlook, sincronizados con la agenda de la promotora")
public class CalendarSyncController {

    private final GetCalendarAuthorizationUrlUseCase getAuthorizationUrl;
    private final CompleteCalendarConnectionUseCase completeConnection;
    private final ListCalendarAccountsUseCase listAccounts;
    private final SyncCalendarUseCase syncCalendar;
    private final DisconnectCalendarUseCase disconnectCalendar;
    private final CalendarSyncWebMapper mapper;
    private final SecurityContextService security;
    private final String integrationsPage;

    public CalendarSyncController(GetCalendarAuthorizationUrlUseCase getAuthorizationUrl, CompleteCalendarConnectionUseCase completeConnection,
                                  ListCalendarAccountsUseCase listAccounts, SyncCalendarUseCase syncCalendar,
                                  DisconnectCalendarUseCase disconnectCalendar, CalendarSyncWebMapper mapper, SecurityContextService security,
                                  @Value("${gresk.frontend.public-url}") String frontendUrl) {
        this.getAuthorizationUrl = getAuthorizationUrl;
        this.completeConnection = completeConnection;
        this.listAccounts = listAccounts;
        this.syncCalendar = syncCalendar;
        this.disconnectCalendar = disconnectCalendar;
        this.mapper = mapper;
        this.security = security;
        this.integrationsPage = frontendUrl + "/promoter/integrations";
    }

    @GetMapping("/{provider}/authorize")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Empezar a conectar un calendario", description = "Da la página del proveedor donde la promotora acepta. Vale diez minutos.")
    @ApiResponse(responseCode = "200", description = "A dónde hay que ir")
    @ApiResponse(responseCode = "422", description = "Ese proveedor no existe o está sin configurar")
    public AuthorizationUrlResponse authorize(@Parameter(description = "`google` u `outlook`") @PathVariable String provider) {
        return new AuthorizationUrlResponse(getAuthorizationUrl.execute(security.currentUserId(), CalendarProvider.parse(provider)));
    }

    /** Público: aquí vuelve el navegador desde el proveedor, sin nuestro JWT. Lo protege el {@code state}. */
    @GetMapping("/{provider}/callback")
    @SecurityRequirements
    @Operation(summary = "Vuelta del proveedor", description = """
            La abre el navegador, no la aplicación. Siempre lleva a la página de integraciones: con `connected=true` si ha ido bien y con \
            `error` y el código del error si no.""")
    @ApiResponse(responseCode = "302", description = "A la página de integraciones")
    public ResponseEntity<Void> callback(
            @PathVariable String provider,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            @Parameter(description = "Lo manda el proveedor si la promotora no acepta") @RequestParam(required = false) String error) {
        UriComponentsBuilder page = UriComponentsBuilder.fromUriString(integrationsPage).queryParam("provider", "{provider}");
        String shownProvider = provider.toLowerCase(Locale.ROOT);
        if (error != null || code == null) return redirect(page.queryParam("error", "CALENDAR_ACCESS_DENIED"), shownProvider);
        try {
            completeConnection.execute(new CompleteCalendarConnectionCommand(CalendarProvider.parse(provider), state, code));
            return redirect(page.queryParam("connected", "true"), shownProvider);
        } catch (DomainException e) {
            log.warn("No se ha podido conectar el calendario: {}", e.getMessage());
            return redirect(page.queryParam("error", e.getCode()), shownProvider);
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Mis calendarios", description = "Como mucho uno por proveedor, también los desconectados.")
    @ApiResponse(responseCode = "200", description = "Las cuentas, por fecha de conexión")
    public List<CalendarSyncAccountResponse> list() {
        return listAccounts.execute(security.currentUserId()).stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/{id}/sync-now")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Sincronizar ya", description = "Trae los cambios del calendario y lleva las entradas nuevas de los próximos 90 días.")
    @ApiResponse(responseCode = "200", description = "Cuánto se ha llevado y traído")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Ya se está sincronizando")
    @ApiResponse(responseCode = "422", description = "Está desconectado o el proveedor ha retirado el permiso")
    @ApiResponse(responseCode = "502", description = "El proveedor ha fallado")
    public SyncResultResponse syncNow(@PathVariable UUID id) {
        SyncResult result = syncCalendar.execute(id, security.currentUserId());
        return new SyncResultResponse(result.pushedCount(), result.pulledCount(), result.syncedAt());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Desconectar", description = "Lo que ya se había traído se queda en la agenda.")
    @ApiResponse(responseCode = "204", description = "Desconectado")
    @ApiResponse(responseCode = "404", description = "No existe o es de otra promotora")
    public void disconnect(@PathVariable UUID id) {
        disconnectCalendar.execute(id, security.currentUserId());
    }

    private static ResponseEntity<Void> redirect(UriComponentsBuilder page, String provider) {
        return ResponseEntity.status(HttpStatus.FOUND).location(page.encode().buildAndExpand(provider).toUri()).build();
    }
}
