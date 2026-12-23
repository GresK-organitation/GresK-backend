package com.gresk.modules.musicdna.domain.model;

import com.gresk.shared.domain.id.UserId;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;

public final class MusicDnaFixtures {

    private MusicDnaFixtures() {}

    /** Lo documentado por alguien que solo escribe reseñas, sin comentario, desde hace un año. */
    public static MusicDnaSignals reviews(int count) {
        return new MusicDnaSignals(count, 0, 0, 0, 0, 0, 0, 0, 0, LocalDate.now().minusYears(1), Instant.now().minus(Duration.ofDays(365)));
    }

    public static UserMusicDna dna(UserId userId, int reviews) {
        return UserMusicDna.calculate(userId, reviews(reviews));
    }

    public static UserMusicDna calculatedAt(UserMusicDna dna, Instant calculatedAt) {
        return new UserMusicDna(dna.userId(), dna.scores(), dna.summaryPhrase(), calculatedAt, dna.dataSufficiency());
    }
}
