package com.gresk.modules.email.infrastructure.web;

import com.gresk.modules.email.application.port.in.CompleteGmailConnectionUseCase;
import com.gresk.modules.email.application.port.in.DisconnectGmailUseCase;
import com.gresk.modules.email.application.port.in.GetGmailAccountUseCase;
import com.gresk.modules.email.application.port.in.StartGmailConnectionUseCase;
import com.gresk.modules.email.application.port.in.SyncRecentEmailsUseCase;
import com.gresk.modules.email.infrastructure.web.dto.GmailAuthorizationUrlResponse;
import com.gresk.modules.email.infrastructure.web.dto.GmailStatusResponse;
import com.gresk.modules.email.infrastructure.web.dto.SyncNowResponse;
import com.gresk.modules.email.infrastructure.web.mapper.EmailWebMapper;
import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Slf4j
@RestController
@RequestMapping("/api/v1/email/gmail")
@Tag(name = "Conexión con Gmail", description = "El Gmail desde el que lee y envía la promotora")
public class GmailAccountController {

    private final GetGmailAccountUseCase getAccount;
    private final StartGmailConnectionUseCase startConnection;
    private final CompleteGmailConnectionUseCase completeConnection;
    private final DisconnectGmailUseCase disconnect;
    private final SyncRecentEmailsUseCase syncRecent;
    private final EmailWebMapper mapper;
    private final SecurityContextService security;
    private final String settingsPage;

    public GmailAccountController(GetGmailAccountUseCase getAccount, StartGmailConnectionUseCase startConnection,
                                  CompleteGmailConnectionUseCase completeConnection, DisconnectGmailUseCase disconnect,
                                  SyncRecentEmailsUseCase syncRecent, EmailWebMapper mapper, SecurityContextService security,
                                  @Value("${gresk.frontend.public-url}") String frontendUrl) {
        this.getAccount = getAccount;
        this.startConnection = startConnection;
        this.completeConnection = completeConnection;
        this.disconnect = disconnect;
        this.syncRecent = syncRecent;
        this.mapper = mapper;
        this.security = security;
        this.settingsPage = frontendUrl + "/promoter/emails/settings";
    }

    @GetMapping("/status")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "¿Está conectado mi Gmail?")
    @ApiResponse(responseCode = "200", description = "El estado; `connected` es false si nunca se ha conectado", content = @Content(examples = @ExampleObject("""
            {"connected": true, "gmailAddress": "promotora@example.com", "status": "CONNECTED", "lastError": null,
             "lastSyncedAt": "2026-12-01T10:00:00Z"}""")))
    public GmailStatusResponse status() {
        return mapper.toResponse(getAccount.execute(security.currentUserId()));
    }

    @GetMapping("/connect")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Empezar a conectar Gmail", description = "Da la página de Google donde la promotora acepta. Vale diez minutos.")
    @ApiResponse(responseCode = "200", description = "A dónde hay que ir")
    public GmailAuthorizationUrlResponse connect() {
        return new GmailAuthorizationUrlResponse(startConnection.execute(security.currentUserId()));
    }

    /** Público: aquí vuelve el navegador desde Google, sin nuestro JWT. Lo protege el {@code state}. */
    @GetMapping("/callback")
    @SecurityRequirements
    @Operation(summary = "Vuelta de Google", description = """
            La abre el navegador, no la aplicación. Siempre lleva a los ajustes del correo: con `connected=true` si ha ido bien y con `error` y el \
            código del error si no.""")
    @ApiResponse(responseCode = "302", description = "A los ajustes del correo")
    public ResponseEntity<Void> callback(@RequestParam(required = false) String code, @RequestParam(required = false) String state,
                                         @Parameter(description = "Lo manda Google si la promotora no acepta") @RequestParam(required = false) String error) {
        if (error != null || code == null) return redirect("error", "GMAIL_ACCESS_DENIED");
        try {
            completeConnection.execute(code, state);
            return redirect("connected", "true");
        } catch (DomainException e) {
            log.warn("No se ha podido conectar Gmail: {}", e.getCode());
            return redirect("error", e.getCode());
        }
    }

    @DeleteMapping("/disconnect")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Desconectar Gmail", description = "Se olvidan las credenciales. Los correos que ya se habían leído se quedan.")
    @ApiResponse(responseCode = "204", description = "Desconectado, o no lo estaba")
    public void disconnect() {
        disconnect.execute(security.currentUserId());
    }

    @PostMapping("/sync-now")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Leer ya los últimos correos", description = "No hace falta para el uso normal: el correo nuevo llega solo.")
    @ApiResponse(responseCode = "200", description = "Cuántos se han leído")
    @ApiResponse(responseCode = "409", description = "Gmail no está conectado o ha retirado el permiso")
    @ApiResponse(responseCode = "502", description = "Gmail no contesta")
    public SyncNowResponse syncNow(@Parameter(description = "Hasta 100") @RequestParam(defaultValue = "50") int max) {
        return new SyncNowResponse(syncRecent.execute(security.currentUserId(), max));
    }

    private ResponseEntity<Void> redirect(String result, String value) {
        URI page = UriComponentsBuilder.fromUriString(settingsPage).queryParam(result, "{value}").encode().buildAndExpand(value).toUri();
        return ResponseEntity.status(HttpStatus.FOUND).location(page).build();
    }
}
