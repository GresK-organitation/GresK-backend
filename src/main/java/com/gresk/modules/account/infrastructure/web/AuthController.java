package com.gresk.modules.account.infrastructure.web;

import com.gresk.modules.account.application.command.LoginCommand;
import com.gresk.modules.account.application.command.RegisterPromoterAccountCommand;
import com.gresk.modules.account.application.command.RegisterUserAccountCommand;
import com.gresk.modules.account.application.dto.Session;
import com.gresk.modules.account.application.port.in.CheckEmailUseCase;
import com.gresk.modules.account.application.port.in.LoginUseCase;
import com.gresk.modules.account.application.port.in.LogoutUseCase;
import com.gresk.modules.account.application.port.in.RefreshSessionUseCase;
import com.gresk.modules.account.application.port.in.RegisterPromoterAccountUseCase;
import com.gresk.modules.account.application.port.in.RegisterUserAccountUseCase;
import com.gresk.modules.account.domain.exception.InvalidRefreshTokenException;
import com.gresk.modules.account.infrastructure.web.dto.AuthResponse;
import com.gresk.modules.account.infrastructure.web.dto.EmailAvailabilityResponse;
import com.gresk.modules.account.infrastructure.web.dto.LoginRequest;
import com.gresk.modules.account.infrastructure.web.dto.RegisterPromoterRequest;
import com.gresk.modules.account.infrastructure.web.dto.RegisterUserRequest;
import com.gresk.modules.account.infrastructure.web.dto.RegisteredAccountResponse;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.infrastructure.ratelimit.RateLimit;
import com.gresk.shared.infrastructure.ratelimit.RateLimits;
import com.gresk.shared.infrastructure.web.FileUploads;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "Registro, inicio de sesión y sesiones")
@RequiredArgsConstructor
public class AuthController {

    private final RegisterUserAccountUseCase registerUserAccount;
    private final RegisterPromoterAccountUseCase registerPromoterAccount;
    private final LoginUseCase login;
    private final CheckEmailUseCase checkEmail;
    private final RefreshSessionUseCase refreshSession;
    private final LogoutUseCase logout;
    private final RefreshTokenCookie cookie;
    private final RateLimits rateLimits;

    @GetMapping("/check-email")
    @Operation(summary = "Comprobar si un email está libre",
            description = "Permite saber si alguien tiene cuenta. Es un riesgo aceptado y limitado por IP: docs/security.md.")
    @ApiResponse(responseCode = "200", description = "Si se puede registrar")
    @ApiResponse(responseCode = "400", description = "No es un email")
    @ApiResponse(responseCode = "429", description = "Demasiadas consultas")
    public EmailAvailabilityResponse checkEmail(@RequestParam String email) {
        return new EmailAvailabilityResponse(checkEmail.isAvailable(email));
    }

    @PostMapping(value = "/register/user", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Registrar un fan", description = "Parte `data` en JSON y `avatar` opcional (JPEG, PNG o WebP). La cuenta queda activa.")
    @ApiResponse(responseCode = "201", description = "Cuenta y perfil creados")
    @ApiResponse(responseCode = "400", description = "Datos no válidos, contraseña débil o imagen no admitida")
    @ApiResponse(responseCode = "409", description = "Ya hay una cuenta con ese email")
    @ApiResponse(responseCode = "429", description = "Demasiados registros")
    public ResponseEntity<RegisteredAccountResponse> registerUser(
            @Valid @RequestPart("data") RegisterUserRequest request,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar) {

        rateLimits.check(RateLimit.REGISTER_EMAIL, request.email());
        AccountId accountId = registerUserAccount.execute(
                RegisterUserAccountCommand.builder()
                        .email(request.email())
                        .rawPassword(request.password())
                        .name(request.name())
                        .description(request.description())
                        .city(request.city())
                        .musicGenres(request.musicGenres())
                        .avatar(FileUploads.profileImage(avatar))
                        .build()
        );
        return registered(accountId, "/api/v1/users/me/dashboard");
    }

    @PostMapping(value = "/register/promoter", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Registrar una promotora", description = "Parte `data` en JSON y `logo` opcional (JPEG, PNG o WebP). La cuenta queda pendiente de aprobación.")
    @ApiResponse(responseCode = "201", description = "Cuenta y perfil creados")
    @ApiResponse(responseCode = "400", description = "Datos no válidos, contraseña débil o imagen no admitida")
    @ApiResponse(responseCode = "409", description = "Ya hay una cuenta con ese email")
    @ApiResponse(responseCode = "429", description = "Demasiados registros")
    public ResponseEntity<RegisteredAccountResponse> registerPromoter(
            @Valid @RequestPart("data") RegisterPromoterRequest request,
            @RequestPart(value = "logo", required = false) MultipartFile logo) {

        rateLimits.check(RateLimit.REGISTER_EMAIL, request.email());
        AccountId accountId = registerPromoterAccount.execute(
                RegisterPromoterAccountCommand.builder()
                        .email(request.email())
                        .rawPassword(request.password())
                        .companyName(request.name())
                        .street(request.street())
                        .city(request.city())
                        .country(request.country())
                        .description(request.description())
                        .musicalGenres(request.musicalGenres())
                        .logo(FileUploads.profileImage(logo))
                        .phone(request.phone())
                        .website(request.website())
                        .build()
        );

        return registered(accountId, "/api/v1/promoters/me");
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión",
            description = "Devuelve el access token en el cuerpo y deja el refresh token en una cookie HttpOnly.")
    @ApiResponse(responseCode = "200", description = "Sesión iniciada")
    @ApiResponse(responseCode = "401", description = "Email o contraseña incorrectos")
    @ApiResponse(responseCode = "403", description = "Cuenta pendiente de aprobación o suspendida")
    @ApiResponse(responseCode = "429", description = "Demasiados intentos")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request,
                                              @RequestHeader(value = HttpHeaders.USER_AGENT, required = false) String userAgent) {
        rateLimits.check(RateLimit.LOGIN_EMAIL, request.email());
        return withSession(login.execute(new LoginCommand(request.email(), request.password(), userAgent)));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar la sesión",
            description = "Cambia el refresh token de la cookie por otro y devuelve un access token nuevo. Cada refresh "
                    + "token vale una vez: si se repite, se cierra la sesión entera.")
    @ApiResponse(responseCode = "200", description = "Sesión renovada")
    @ApiResponse(responseCode = "401", description = "No hay sesión, ha caducado o su token ya se había usado")
    public ResponseEntity<AuthResponse> refresh(@CookieValue(value = RefreshTokenCookie.NAME, required = false) String refreshToken,
                                                @RequestHeader(value = HttpHeaders.USER_AGENT, required = false) String userAgent,
                                                HttpServletResponse response) {
        try {
            return withSession(refreshSession.execute(refreshToken, userAgent));
        } catch (InvalidRefreshTokenException e) {
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.cleared());   // la respuesta de error la escribe el advice
            throw e;
        }
    }

    @PostMapping("/logout")
    @Operation(summary = "Cerrar la sesión de este dispositivo", description = "Responde 204 aunque no hubiera sesión.")
    @ApiResponse(responseCode = "204", description = "Sesión cerrada")
    public ResponseEntity<Void> logout(@CookieValue(value = RefreshTokenCookie.NAME, required = false) String refreshToken) {
        logout.logout(refreshToken);
        return loggedOut();
    }

    @PostMapping("/logout-all")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Cerrar la sesión en todos los dispositivos")
    @ApiResponse(responseCode = "204", description = "Sesiones cerradas")
    @ApiResponse(responseCode = "401", description = "Falta el access token")
    public ResponseEntity<Void> logoutAll(@AuthenticationPrincipal String accountId) {
        logout.logoutAll(UUID.fromString(accountId));
        return loggedOut();
    }

    private static ResponseEntity<RegisteredAccountResponse> registered(AccountId accountId, String profile) {
        return ResponseEntity.created(URI.create(profile)).body(new RegisteredAccountResponse(accountId.value()));
    }

    private ResponseEntity<AuthResponse> withSession(Session session) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.of(session.refreshToken()))
                .body(new AuthResponse(session.accessToken().token(), session.accessToken().expiresIn()));
    }

    private ResponseEntity<Void> loggedOut() {
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie.cleared()).build();
    }
}
