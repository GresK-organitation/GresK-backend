package com.gresk.modules.discovery.domain.model.valueobject;

/** Estado de una señal de demanda. Nunca se borra físicamente al hacer toggle: se retira/reactiva. */
public enum DemandSignalStatus {
    ACTIVE,
    WITHDRAWN
}
