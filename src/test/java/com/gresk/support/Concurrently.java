package com.gresk.support;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Ejecuta varias acciones a la vez, para comprobar qué pasa cuando coinciden. */
public final class Concurrently {

    private Concurrently() {}

    /** Cada acción va en su hilo y todas arrancan juntas. Devuelve sus resultados en el mismo orden. */
    public static <T> List<T> run(List<Callable<T>> actions) throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(actions.size())) {
            List<Future<T>> futures = new ArrayList<>();
            for (Callable<T> action : actions) {
                futures.add(pool.submit(() -> {
                    start.await();
                    return action.call();
                }));
            }
            start.countDown();
            List<T> results = new ArrayList<>();
            for (Future<T> future : futures) results.add(future.get());
            return results;
        }
    }
}
