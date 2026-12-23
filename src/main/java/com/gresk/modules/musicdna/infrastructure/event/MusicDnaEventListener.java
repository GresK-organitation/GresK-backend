package com.gresk.modules.musicdna.infrastructure.event;

import com.gresk.modules.journal.api.event.JournalEntryCreatedEvent;
import com.gresk.modules.musicdna.application.port.in.RefreshUserMusicDnaUseCase;
import com.gresk.modules.review.api.event.ReviewSubmittedEvent;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Pone al día el ADN musical de quien documenta un concierto. Recibir un evento dos veces no cambia nada. */
@Component
@RequiredArgsConstructor
public class MusicDnaEventListener {

    private final RefreshUserMusicDnaUseCase refresh;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onReviewSubmitted(ReviewSubmittedEvent event) {
        refresh.execute(UserId.of(event.userId()));
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onJournalEntryCreated(JournalEntryCreatedEvent event) {
        refresh.execute(UserId.of(event.userId()));
    }
}
