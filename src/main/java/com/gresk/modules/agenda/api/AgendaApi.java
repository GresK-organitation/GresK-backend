package com.gresk.modules.agenda.api;

/** Lo que otros módulos pueden hacer con la agenda de una promotora. */
public interface AgendaApi {

    void addTask(NewTask task);
}
