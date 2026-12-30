package com.gresk.modules.user.infrastructure.web;

import com.gresk.modules.user.application.port.in.GetUserDashboardUseCase;
import com.gresk.modules.user.application.port.in.UpdateUserAvatarUseCase;
import com.gresk.modules.user.application.port.in.UpdateUserProfileUseCase;
import com.gresk.modules.user.infrastructure.web.dto.UpdateUserProfileRequest;
import com.gresk.modules.user.infrastructure.web.dto.UserDashboardResponse;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.FileUploads;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/users/me")
@PreAuthorize("hasRole('USER')")
@Tag(name = "Perfil de fan", description = "El perfil propio y sus recomendaciones. Solo fans")
@RequiredArgsConstructor
public class UserController {

    private final UpdateUserProfileUseCase updateProfile;
    private final UpdateUserAvatarUseCase updateAvatar;
    private final GetUserDashboardUseCase getDashboard;
    private final SecurityContextService security;

    @GetMapping("/dashboard")
    @Operation(summary = "Mi inicio",
            description = "Mi perfil, hasta tres conciertos y hasta tres canciones. Si Spotify no responde, `music` va vacía.")
    @ApiResponse(responseCode = "200", description = "Perfil y recomendaciones")
    @ApiResponse(responseCode = "404", description = "La cuenta no tiene perfil de fan")
    public UserDashboardResponse dashboard() {
        return UserDashboardResponse.from(getDashboard.execute(security.currentUserId()));
    }

    @PutMapping
    @Operation(summary = "Editar mi perfil", description = "Sustituye el nombre, la descripción, la ciudad y los géneros.")
    @ApiResponse(responseCode = "204", description = "Perfil guardado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "La cuenta no tiene perfil de fan")
    public ResponseEntity<Void> updateProfile(@Valid @RequestBody UpdateUserProfileRequest request) {
        updateProfile.execute(security.currentUserId(), request.toCommand());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Cambiar mi foto", description = "JPEG, PNG o WebP.")
    @ApiResponse(responseCode = "204", description = "Foto guardada")
    @ApiResponse(responseCode = "404", description = "La cuenta no tiene perfil de fan")
    @ApiResponse(responseCode = "413", description = "La imagen pesa demasiado")
    @ApiResponse(responseCode = "502", description = "No se ha podido guardar la imagen")
    public ResponseEntity<Void> updateAvatar(@RequestPart("file") MultipartFile file) {
        updateAvatar.execute(security.currentUserId(), FileUploads.profileImage(file));
        return ResponseEntity.noContent().build();
    }
}
