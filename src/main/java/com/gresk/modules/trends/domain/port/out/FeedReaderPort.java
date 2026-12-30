package com.gresk.modules.trends.domain.port.out;

import com.gresk.modules.trends.domain.exception.FeedUnavailableException;
import com.gresk.modules.trends.domain.model.FeedEntry;

import java.util.List;

/** Lee el feed de un medio por internet. Nunca abre los artículos: solo lo que el propio feed enseña. */
public interface FeedReaderPort {

    /**
     * Las últimas entradas, con los textos sin HTML. Llama a un servidor ajeno: siempre fuera de una transacción.
     *
     * @throws com.gresk.modules.trends.domain.exception.FeedUnavailableException si no se puede leer
     */
    List<FeedEntry> read(String feedUrl);
}
