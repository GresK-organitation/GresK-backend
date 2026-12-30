package com.gresk.modules.agenda.domain.model.valueobject;

import java.util.List;

/**
 * Lo que ha cambiado fuera desde la última vez.
 *
 * @param nextSyncToken desde dónde seguir la próxima vez
 */
public record ExternalChanges(List<ExternalEvent> changed, List<String> deletedIds, String nextSyncToken) {}
