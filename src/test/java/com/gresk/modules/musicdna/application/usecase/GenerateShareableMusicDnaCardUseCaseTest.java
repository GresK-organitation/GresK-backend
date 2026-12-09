package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.domain.exception.MusicDnaNotShareableException;
import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardImageRenderer;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardRepository;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaSignals;
import com.gresk.modules.user.domain.model.UserId;
import com.gresk.shared.domain.port.out.ImageStoragePort;
import com.gresk.shared.domain.valueobject.AssetId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenerateShareableMusicDnaCardUseCaseTest {

    @Mock private MusicDnaRepository        musicDnaRepository;
    @Mock private MusicDnaCardRepository    cardRepository;
    @Mock private MusicDnaCardImageRenderer renderer;
    @Mock private ImageStoragePort          imageStoragePort;

    private GenerateShareableMusicDnaCardUseCase useCase;
    private final UserId userId = UserId.of(UUID.randomUUID());

    @BeforeEach
    void setUp() {
        useCase = new GenerateShareableMusicDnaCardUseCase(musicDnaRepository, cardRepository, renderer, imageStoragePort);
    }

    private UserMusicDna establishedDna() {
        MusicDnaSignals signals = new MusicDnaSignals(8, 2, 5, 2, 3, 3, 3, 2, 0,
                LocalDate.now().minusYears(1), Instant.now().minusSeconds(3600));
        return UserMusicDna.calculate(userId, signals);
    }

    @Test
    void lanzaExcepcionSiNoHayAdnCalculadoTodavia() {
        when(musicDnaRepository.findByUserId(userId)).thenReturn(Optional.empty());

        assertThrows(MusicDnaNotShareableException.class, () -> useCase.execute(userId));
        verifyNoInteractions(renderer, imageStoragePort);
    }

    @Test
    void lanzaExcepcionSiElAdnTieneDatosInsuficientes() {
        MusicDnaSignals signals = new MusicDnaSignals(1, 0, 0, 0, 0, 0, 1, 0, 0,
                LocalDate.now(), Instant.now());
        UserMusicDna dna = UserMusicDna.calculate(userId, signals);
        when(musicDnaRepository.findByUserId(userId)).thenReturn(Optional.of(dna));

        assertThrows(MusicDnaNotShareableException.class, () -> useCase.execute(userId));
        verifyNoInteractions(renderer, imageStoragePort);
    }

    @Test
    void generaUnaCartaNuevaSiNoExisteNinguna() {
        UserMusicDna dna = establishedDna();
        when(musicDnaRepository.findByUserId(userId)).thenReturn(Optional.of(dna));
        when(cardRepository.findLatestByUserId(userId)).thenReturn(Optional.empty());
        when(renderer.renderPng(dna)).thenReturn(new byte[]{1, 2, 3});
        when(imageStoragePort.uploadBytes(any(), any(), any())).thenReturn(AssetId.of("musicdna/cards/abc"));
        when(cardRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        MusicDnaCard card = useCase.execute(userId);

        assertEquals(userId, card.userId());
        verify(imageStoragePort).uploadBytes(new byte[]{1, 2, 3}, userId.value().toString(), "musicdna/cards");
        verify(cardRepository).save(any());
    }

    @Test
    void reutilizaLaCartaExistenteSiYaCorrespondeAlAdnActual() {
        UserMusicDna dna = establishedDna();
        MusicDnaCard existing = MusicDnaCard.issue(userId, AssetId.of("musicdna/cards/existing"), dna);
        when(musicDnaRepository.findByUserId(userId)).thenReturn(Optional.of(dna));
        when(cardRepository.findLatestByUserId(userId)).thenReturn(Optional.of(existing));

        MusicDnaCard result = useCase.execute(userId);

        assertSame(existing, result);
        verifyNoInteractions(renderer, imageStoragePort);
        verify(cardRepository, never()).save(any());
    }
}
