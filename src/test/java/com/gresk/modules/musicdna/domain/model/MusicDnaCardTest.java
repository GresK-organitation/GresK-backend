package com.gresk.modules.musicdna.domain.model;

import com.gresk.modules.musicdna.domain.port.out.MusicDnaSignals;
import com.gresk.modules.user.domain.model.UserId;
import com.gresk.shared.domain.valueobject.AssetId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MusicDnaCardTest {

    private final UserId userId = UserId.of(UUID.randomUUID());

    private UserMusicDna someDna() {
        MusicDnaSignals signals = new MusicDnaSignals(3, 1, 2, 1, 3, 3, 2, 2, 0,
                LocalDate.now().minusYears(1), Instant.now().minusSeconds(3600));
        return UserMusicDna.calculate(userId, signals);
    }

    @Test
    void issue_generaUnTokenOpacoNoDerivableDelUserId() {
        UserMusicDna dna = someDna();
        MusicDnaCard card = MusicDnaCard.issue(userId, AssetId.of("musicdna/cards/abc"), dna);

        assertNotNull(card.shareToken());
        assertFalse(card.shareToken().contains(userId.toString()));
        assertEquals(dna.getSummaryPhrase(), card.summaryPhrase());
        assertEquals(dna.getCalculatedAt(), card.sourceDnaCalculatedAt());
    }

    @Test
    void isCurrentFor_esFalsoSiElAdnSeRecalculoDespues() {
        UserMusicDna dna = someDna();
        MusicDnaCard card = MusicDnaCard.issue(userId, AssetId.of("musicdna/cards/abc"), dna);

        UserMusicDna recalculated = UserMusicDna.reconstitute(
                dna.getId(), userId, dna.getIntensidad(), dna.getDiversidad(), dna.getCriticidad(),
                dna.getLocalismo(), dna.getAntiguedad(), dna.getAutenticidad(),
                dna.getSummaryPhrase(), Instant.now().plusSeconds(60), dna.getDataSufficiency());

        assertTrue(card.isCurrentFor(dna));
        assertFalse(card.isCurrentFor(recalculated));
    }
}
