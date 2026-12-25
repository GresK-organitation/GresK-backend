package com.gresk.modules.journal.application.dto;

import com.gresk.modules.journal.domain.model.JournalEntry;

import java.util.List;

/** Qué entradas se han importado y cuáles no. */
public record BulkCreateResult(List<JournalEntry> created, List<Failure> failures) {

    /** @param index posición en la petición, desde 0 */
    public record Failure(int index, String reason) {}
}
