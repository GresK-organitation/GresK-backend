package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Resuelve una carta por su share token. Pensado para el endpoint público
 * de aterrizaje — el resultado nunca debe exponer el {@code userId}.
 */
@Service
@RequiredArgsConstructor
public class GetShareableMusicDnaCardUseCase {

    private final MusicDnaCardRepository cardRepository;

    public Optional<MusicDnaCard> execute(String shareToken) {
        return cardRepository.findByShareToken(shareToken);
    }
}
