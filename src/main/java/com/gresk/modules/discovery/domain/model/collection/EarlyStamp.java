package com.gresk.modules.discovery.domain.model.collection;

/** El sello «Lo viste antes» de un descubrimiento. */
public enum EarlyStamp {
    NONE,
    /** El artista es ahora más grande que cuando lo descubrió. */
    GREW,
    /** Lo ha visto en directo después de descubrirlo. */
    ATTENDED
}
