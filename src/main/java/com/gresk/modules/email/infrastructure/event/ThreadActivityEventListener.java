package com.gresk.modules.email.infrastructure.event;

import com.gresk.modules.email.api.event.ThreadActivityEvent;
import com.gresk.modules.email.application.port.in.SummarizeThreadUseCase;
import com.gresk.shared.domain.exception.DomainException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Arrays;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/** Pone al día el resumen de una negociación con cada mensaje. */
@Slf4j
@Component
public class ThreadActivityEventListener {

    private static final int TURNS = 32;

    private final SummarizeThreadUseCase summarizeThread;
    /** Dos mensajes seguidos del mismo hilo van en fila: el segundo ve lo que hizo el primero y no paga otra vez a la IA. */
    private final Lock[] turns = new Lock[TURNS];

    public ThreadActivityEventListener(SummarizeThreadUseCase summarizeThread) {
        this.summarizeThread = summarizeThread;
        Arrays.setAll(turns, i -> new ReentrantLock());
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onThreadActivity(ThreadActivityEvent event) {
        Lock turn = turns[Math.floorMod(event.hashCode(), TURNS)];
        turn.lock();
        try {
            summarizeThread.refreshIfNeeded(event.promoterId(), event.threadId());
        } catch (DomainException e) {
            log.warn("No se ha podido resumir el hilo {}: {}", event.threadId(), e.getCode());
        } catch (RuntimeException e) {
            log.error("No se ha podido resumir el hilo {}", event.threadId(), e);
        } finally {
            turn.unlock();
        }
    }
}
