package com.gresk.modules.agenda.api;

import java.util.List;
import java.util.UUID;

/** Lo que otros módulos pueden hacer con la agenda de una promotora. */
public interface AgendaApi {

    /** Si ya se añadió una con ese id, no hace nada. */
    void addTask(NewTask task);

    /** Las tareas sin hacer de un evento, por fecha y las que no tienen al final. */
    List<TaskView> findOpenTasks(UUID eventId, UUID promoterId, int limit);
}
