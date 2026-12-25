package com.gresk.modules.agenda.domain.model.valueobject;

import com.gresk.modules.agenda.domain.exception.UnsupportedCalendarProviderException;

import java.util.Arrays;

public enum CalendarProvider {
    GOOGLE,
    OUTLOOK;

    /** Sin distinguir mayúsculas. */
    public static CalendarProvider parse(String name) {
        return Arrays.stream(values()).filter(provider -> provider.name().equalsIgnoreCase(name)).findFirst()
                .orElseThrow(() -> new UnsupportedCalendarProviderException(name));
    }
}
