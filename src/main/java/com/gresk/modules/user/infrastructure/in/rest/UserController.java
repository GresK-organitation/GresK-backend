package com.gresk.modules.user.infrastructure.in.rest;

import com.gresk.shared.infrastructure.web.FileUploads;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.modules.review.application.usecase.GetUserAttendedEventsUseCase;
import com.gresk.modules.review.infrastructure.web.AttendedEventResponse;
import com.gresk.modules.user.application.dto.UserDashboardDTO;
import com.gresk.modules.user.domain.port.in.GetUserDashboardUseCase;
import com.gresk.modules.user.domain.port.in.UpdateUserAvatarUseCase;
import com.gresk.modules.user.domain.port.in.UpdateUserUseCase;
import com.gresk.modules.user.infrastructure.in.rest.dto.request.UpdateUserProfileRequest;
import com.gresk.modules.user.infrastructure.in.rest.dto.response.UserDashboardResponseDTO;
import com.gresk.modules.user.infrastructure.in.rest.mapper.UserRestMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UpdateUserUseCase               updateUseCase;
    private final UpdateUserAvatarUseCase         updateAvatarUseCase;
    private final GetUserDashboardUseCase         getDashboardUseCase;
    private final GetUserAttendedEventsUseCase    getUserAttendedEventsUseCase;
    private final SecurityContextService          securityContextService;

    @GetMapping("/me/dashboard")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<UserDashboardResponseDTO> getDashboard() {
        UUID id = securityContextService.currentUserId();
        UserDashboardDTO dto = getDashboardUseCase.execute(id);
        return ResponseEntity.ok(UserDashboardResponseDTO.from(dto));
    }

    @GetMapping("/me/events")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AttendedEventResponse>> getMyEvents() {
        UUID id = securityContextService.currentUserId();
        return ResponseEntity.ok(getUserAttendedEventsUseCase.execute(id));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> updateMe(@Valid @RequestBody UpdateUserProfileRequest request) {
        UUID id = securityContextService.currentUserId();
        updateUseCase.execute(id, UserRestMapper.toUpdateUsercommand(request));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> updateAvatar(@RequestPart("file") MultipartFile file) {
        UUID id = securityContextService.currentUserId();
        updateAvatarUseCase.execute(id, FileUploads.profileImage(file));
        return ResponseEntity.noContent().build();
    }
}
