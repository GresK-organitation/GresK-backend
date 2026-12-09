package com.gresk.modules.social.application.usecase;

import com.gresk.modules.social.domain.exception.PrivateAccountException;
import com.gresk.modules.social.domain.port.out.UserDirectoryPort;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.social.domain.port.out.UserPrivacyRepository;
import com.gresk.modules.user.domain.model.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListFollowersServiceTest {

    @Mock private UserFollowRepository userFollowRepository;
    @Mock private UserPrivacyRepository userPrivacyRepository;
    @Mock private UserDirectoryPort userDirectoryPort;

    private final UserId ownerId = UserId.of(UUID.randomUUID());
    private final UserId viewerId = UserId.of(UUID.randomUUID());

    private ListFollowersService service;

    @BeforeEach
    void setUp() {
        service = new ListFollowersService(userFollowRepository, userPrivacyRepository, userDirectoryPort);
    }

    @Test
    void rechazaListarFollowersDeUnaCuentaPrivadaSiElViewerNoLaSigue() {
        when(userPrivacyRepository.isPrivate(ownerId)).thenReturn(true);
        when(userFollowRepository.isFollowing(viewerId, ownerId)).thenReturn(false);

        assertThrows(PrivateAccountException.class, () -> service.execute(viewerId, ownerId, 0, 20));
    }

    @Test
    void permiteAlPropioDuenoListarSusFollowersAunSiendoPrivada() {
        when(userFollowRepository.findFollowerIds(ownerId, PageRequest.of(0, 20))).thenReturn(List.of());
        when(userDirectoryPort.findSummaries(List.of())).thenReturn(List.of());

        service.execute(ownerId, ownerId, 0, 20);
        // No exception: el dueño siempre puede ver su propia lista de followers.
    }

    @Test
    void permiteAUnFollowerAceptadoListarLosFollowersDeUnaCuentaPrivada() {
        when(userPrivacyRepository.isPrivate(ownerId)).thenReturn(true);
        when(userFollowRepository.isFollowing(viewerId, ownerId)).thenReturn(true);
        when(userFollowRepository.findFollowerIds(ownerId, PageRequest.of(0, 20))).thenReturn(List.of());
        when(userDirectoryPort.findSummaries(List.of())).thenReturn(List.of());

        service.execute(viewerId, ownerId, 0, 20);
        // No exception: un follower aceptado puede ver la lista.
    }
}
