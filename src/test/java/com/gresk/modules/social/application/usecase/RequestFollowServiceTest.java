package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.application.dto.FollowOutcome;
import com.gresk.modules.social.domain.exception.CannotFollowSelfException;
import com.gresk.modules.social.domain.exception.UserNotFoundException;
import com.gresk.modules.social.domain.model.FollowRequest;
import com.gresk.modules.social.domain.model.valueobject.FollowRequestStatus;
import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.social.domain.port.out.UserDirectoryPort;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.social.domain.port.out.UserPrivacyRepository;
import com.gresk.modules.user.domain.model.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RequestFollowServiceTest {

    @Mock private UserFollowRepository userFollowRepository;
    @Mock private FollowRequestRepository followRequestRepository;
    @Mock private UserPrivacyRepository userPrivacyRepository;
    @Mock private UserDirectoryPort userDirectoryPort;
    @Mock private ApplicationEventPublisher eventPublisher;

    private final UserId requesterId = UserId.of(UUID.randomUUID());
    private final UserId targetId = UserId.of(UUID.randomUUID());

    private RequestFollowService service;

    @BeforeEach
    void setUp() {
        service = new RequestFollowService(
                userFollowRepository, followRequestRepository, userPrivacyRepository, userDirectoryPort, eventPublisher);
    }

    @Test
    void rechazaSeguirseAUnoMismo() {
        assertThrows(CannotFollowSelfException.class, () -> service.execute(requesterId, requesterId));
        verify(userFollowRepository, never()).follow(any(), any());
    }

    @Test
    void rechazaSiElUsuarioObjetivoNoExiste() {
        when(userDirectoryPort.existsById(targetId)).thenReturn(false);

        assertThrows(UserNotFoundException.class, () -> service.execute(requesterId, targetId));
    }

    @Test
    void devuelveAlreadyFollowingSiYaLoSigue() {
        when(userDirectoryPort.existsById(targetId)).thenReturn(true);
        when(userFollowRepository.isFollowing(requesterId, targetId)).thenReturn(true);

        FollowOutcome outcome = service.execute(requesterId, targetId);

        assertEquals(FollowOutcome.ALREADY_FOLLOWING, outcome);
        verify(userFollowRepository, never()).follow(any(), any());
    }

    @Test
    void sigueDirectamenteUnaCuentaPublica() {
        when(userDirectoryPort.existsById(targetId)).thenReturn(true);
        when(userFollowRepository.isFollowing(requesterId, targetId)).thenReturn(false);
        when(userPrivacyRepository.isPrivate(targetId)).thenReturn(false);

        FollowOutcome outcome = service.execute(requesterId, targetId);

        assertEquals(FollowOutcome.FOLLOWING, outcome);
        verify(userFollowRepository).follow(requesterId, targetId);
        verify(followRequestRepository, never()).save(any());
    }

    @Test
    void creaSolicitudPendienteParaCuentaPrivadaSinSolicitudPrevia() {
        when(userDirectoryPort.existsById(targetId)).thenReturn(true);
        when(userFollowRepository.isFollowing(requesterId, targetId)).thenReturn(false);
        when(userPrivacyRepository.isPrivate(targetId)).thenReturn(true);
        when(followRequestRepository.find(requesterId, targetId)).thenReturn(Optional.empty());

        FollowOutcome outcome = service.execute(requesterId, targetId);

        assertEquals(FollowOutcome.REQUEST_PENDING, outcome);
        ArgumentCaptor<FollowRequest> captor = ArgumentCaptor.forClass(FollowRequest.class);
        verify(followRequestRepository).save(captor.capture());
        assertEquals(FollowRequestStatus.PENDING, captor.getValue().getStatus());
        verify(userFollowRepository, never()).follow(any(), any());
    }

    @Test
    void devuelveAlreadyPendingSiYaHayUnaSolicitudPendiente() {
        when(userDirectoryPort.existsById(targetId)).thenReturn(true);
        when(userFollowRepository.isFollowing(requesterId, targetId)).thenReturn(false);
        when(userPrivacyRepository.isPrivate(targetId)).thenReturn(true);
        when(followRequestRepository.find(requesterId, targetId))
                .thenReturn(Optional.of(FollowRequest.create(requesterId, targetId)));

        FollowOutcome outcome = service.execute(requesterId, targetId);

        assertEquals(FollowOutcome.ALREADY_PENDING, outcome);
        verify(followRequestRepository, never()).save(any());
    }

    @Test
    void reactivaUnaSolicitudRechazadaEnVezDeDuplicarla() {
        FollowRequest rejected = FollowRequest.reconstitute(
                com.gresk.modules.social.domain.model.FollowRequestId.generate(),
                requesterId, targetId, FollowRequestStatus.REJECTED, Instant.now().minusSeconds(3600), Instant.now());

        when(userDirectoryPort.existsById(targetId)).thenReturn(true);
        when(userFollowRepository.isFollowing(requesterId, targetId)).thenReturn(false);
        when(userPrivacyRepository.isPrivate(targetId)).thenReturn(true);
        when(followRequestRepository.find(requesterId, targetId)).thenReturn(Optional.of(rejected));

        FollowOutcome outcome = service.execute(requesterId, targetId);

        assertEquals(FollowOutcome.REQUEST_PENDING, outcome);
        ArgumentCaptor<FollowRequest> captor = ArgumentCaptor.forClass(FollowRequest.class);
        verify(followRequestRepository).save(captor.capture());
        assertEquals(FollowRequestStatus.PENDING, captor.getValue().getStatus());
        assertEquals(rejected.getId(), captor.getValue().getId());
    }
}
