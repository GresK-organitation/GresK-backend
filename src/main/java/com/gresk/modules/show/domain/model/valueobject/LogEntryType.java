package com.gresk.modules.show.domain.model.valueobject;

public enum LogEntryType {
    COMMUNICATION,
    DECISION,
    AGREEMENT,
    INCIDENT,
    /** Se apunta sola con cada cambio de estado. */
    STATUS_CHANGE,
    NOTE
}
