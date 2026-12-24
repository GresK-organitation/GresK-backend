package com.gresk.modules.email.application.port.in;

/** Recupera lo que se quedó a medias: correos por clasificar y borradores aprobados que no consta que se enviaran. */
public interface RecoverPendingWorkUseCase {

    void execute();
}
