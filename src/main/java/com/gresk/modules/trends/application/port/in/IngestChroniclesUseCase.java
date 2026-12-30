package com.gresk.modules.trends.application.port.in;

/** Lee los medios aprobados y publica lo nuevo. Se puede repetir sin duplicar nada, y el fallo de un medio no afecta a los demás. */
public interface IngestChroniclesUseCase {

    /** @return cuántas crónicas nuevas hay */
    int execute();
}
