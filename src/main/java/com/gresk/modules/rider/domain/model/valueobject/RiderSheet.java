package com.gresk.modules.rider.domain.model.valueobject;

import com.gresk.modules.rider.domain.exception.InvalidRiderDataException;

import java.util.List;

/**
 * Los datos generales del rider: todo menos los ítems.
 *
 * @param staff         quién viaja, en su orden
 * @param stageElements plano del escenario
 */
public record RiderSheet(String name, SoundCheck soundCheck, List<StaffMember> staff, StageDimensions stageDimensions,
                         List<StageElement> stageElements, String additionalNotes, String hospitalityNotes) {

    private static final int MAX_NAME = 255;
    private static final String COPY = " (copia)";

    public RiderSheet {
        if (name == null || name.isBlank()) throw new InvalidRiderDataException("Ponle un nombre al rider");
        name = name.trim();
        staff = List.copyOf(staff);
        stageElements = List.copyOf(stageElements);
        additionalNotes = blankToNull(additionalNotes);
        hospitalityNotes = blankToNull(hospitalityNotes);
    }

    public static RiderSheet named(String name) {
        return new RiderSheet(name, SoundCheck.UNSPECIFIED, List.of(), StageDimensions.UNSPECIFIED, List.of(), null, null);
    }

    public RiderSheet copy() {
        String kept = name.length() + COPY.length() > MAX_NAME ? name.substring(0, MAX_NAME - COPY.length()) : name;
        return new RiderSheet(kept + COPY, soundCheck, staff, stageDimensions, stageElements, additionalNotes, hospitalityNotes);
    }

    private static String blankToNull(String text) {
        return text == null || text.isBlank() ? null : text;
    }
}
