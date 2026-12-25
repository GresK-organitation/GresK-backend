package com.gresk.modules.passport.domain.model;

/** El nivel de un fan, según cuántos sellos activos tiene. */
public enum LoyaltyLevel {
    BRONZE(0),
    SILVER(3),
    GOLD(8),
    PLATINUM(15);

    private final int stampsNeeded;

    LoyaltyLevel(int stampsNeeded) {
        this.stampsNeeded = stampsNeeded;
    }

    /** El más alto al que llegan esos sellos. */
    public static LoyaltyLevel forStamps(long activeStamps) {
        LoyaltyLevel reached = BRONZE;
        for (LoyaltyLevel level : values()) {
            if (activeStamps >= level.stampsNeeded) reached = level;
        }
        return reached;
    }

    public boolean isAtLeast(LoyaltyLevel other) {
        return compareTo(other) >= 0;
    }
}
