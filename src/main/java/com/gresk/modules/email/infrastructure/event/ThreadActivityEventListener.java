package com.gresk.modules.email.infrastructure.event;

import com.gresk.modules.email.application.event.ThreadActivityEvent;
import com.gresk.modules.email.application.usecase.SummarizeThreadUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Refresca la negociación de un hilo tras un mensaje nuevo, ya fuera de la transacción del correo para
 * que un fallo de la IA no afecte al procesado. Se serializa por hilo: si llegan dos mensajes seguidos,
 * la segunda ejecución ve el estado ya actualizado y se salta si no hay nada nuevo.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ThreadActivityEventListener {

    private final SummarizeThreadUseCase summarizeThread;
    private final ConcurrentHashMap<String, ReentrantLock> locks = new ConcurrentHashMap<>();

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onThreadActivity(ThreadActivityEvent event) {
        String key = event.promoterId() + "|" + event.threadId();
        ReentrantLock lock = locks.computeIfAbsent(key, k -> new ReentrantLock());
        lock.lock();
        try {
            summarizeThread.execute(event.promoterId(), event.threadId(), false);
        } catch (Exception e) {
            log.warn("Negotiation summary failed for thread {}: {}", event.threadId(), e.getMessage());
        } finally {
            lock.unlock();
            if (!lock.hasQueuedThreads()) locks.remove(key, lock);
        }
    }
}
