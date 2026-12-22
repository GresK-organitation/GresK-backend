package com.gresk.modules.musicdna.infrastructure.adapter;

import com.gresk.modules.musicdna.domain.port.out.MusicDnaSignals;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaSignalsPort;
import com.gresk.modules.musicdna.infrastructure.persistence.JournalSignalsRow;
import com.gresk.modules.musicdna.infrastructure.persistence.MusicDnaSignalsQueryRepository;
import com.gresk.modules.musicdna.infrastructure.persistence.ReviewSignalsRow;
import com.gresk.modules.user.api.UserApi;
import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Compone las queries agregadas de {@link MusicDnaSignalsQueryRepository}
 * con la api de `user` para ensamblar el DTO
 * {@link MusicDnaSignals} — lo único que ve el dominio de musicdna.
 */
@Component
@RequiredArgsConstructor
public class JpaMusicDnaSignalsAdapter implements MusicDnaSignalsPort {

    private final MusicDnaSignalsQueryRepository queryRepository;
    private final UserApi users;

    @Override
    public MusicDnaSignals findSignals(UserId userId) {
        UserView user = users.get(userId.value());

        ReviewSignalsRow  reviewSignals  = queryRepository.findReviewSignals(userId.value());
        JournalSignalsRow journalSignals = queryRepository.findJournalSignals(userId.value());
        int       distinctGenresMin2   = queryRepository.countDistinctGenresMin2(userId.value());
        LocalDate oldestDocumentedDate = queryRepository.findOldestDocumentedDate(userId.value());

        return new MusicDnaSignals(
                reviewSignals.getReviewCount(),
                journalSignals.getJournalCount(),
                reviewSignals.getWrittenCount(),
                journalSignals.getWrittenCount(),
                reviewSignals.getTotalLikes(),
                journalSignals.getTotalCustomCriteria(),
                distinctGenresMin2,
                reviewSignals.getLocalMatches(),
                journalSignals.getLocalMatches(),
                oldestDocumentedDate,
                user.createdAt()
        );
    }

    @Override
    public List<UserId> findUserIdsWithActivitySince(Instant since) {
        return queryRepository.findUserIdsWithActivitySince(since).stream().map(UserId::of).toList();
    }

    @Override
    public List<String> findTopGenres(UserId userId, int limit) {
        return queryRepository.findTopGenres(userId.value(), limit);
    }
}
