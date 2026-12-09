package com.gresk.modules.passport.domain.model.valueobject;

public enum LoyaltyLevel {
    BRONZE(0), SILVER(3), GOLD(8), PLATINUM(15);

    private final int minActiveStamps;

    LoyaltyLevel(int minActiveStamps) {
        this.minActiveStamps = minActiveStamps;
    }

    public int minActiveStamps() { return minActiveStamps; }

    public boolean isHigherThan(LoyaltyLevel other) { return this.ordinal() > other.ordinal(); }

    public boolean isAtLeast(LoyaltyLevel other) { return this.ordinal() >= other.ordinal(); }

    public static LoyaltyLevel resolveFor(long activeStampCount) {
        LoyaltyLevel resolved = BRONZE;
        for (LoyaltyLevel level : values()) {
            if (activeStampCount >= level.minActiveStamps) {
                resolved = level;
            }
        }
        return resolved;
    }
}
