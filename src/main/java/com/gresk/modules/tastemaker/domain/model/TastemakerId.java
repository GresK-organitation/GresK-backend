package com.gresk.modules.tastemaker.domain.model;

import java.util.UUID;

public record TastemakerId(UUID value) {

    public TastemakerId {
        if (value == null) throw new IllegalArgumentException("TastemakerId cannot be null");
    }

    public static TastemakerId generate() {
        return new TastemakerId(UUID.randomUUID());
    }

    public static TastemakerId of(UUID value) {
        return new TastemakerId(value);
    }

    public static TastemakerId of(String value) {
        try {
            return new TastemakerId(UUID.fromString(value));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid TastemakerId format: " + value, e);
        }
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
