package com.gresk.modules.artist.application.port.in.documents;

/** Invocado por el scheduler diario; genera DocumentExpiryAlert para documentos
 *  próximos a caducar y notifica por email. */
public interface CheckDocumentExpiryUseCase {
    void execute();
}
