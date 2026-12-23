package com.gresk.modules.artist.application.port.in.documents;

/** Avisa a cada promotora, en el panel y por email, de los documentos que caducan en los próximos 90 días. */
public interface CheckDocumentExpiryUseCase {

    void execute();
}
