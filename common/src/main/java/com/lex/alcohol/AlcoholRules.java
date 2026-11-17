package com.lex.alcohol;

public final class AlcoholRules {
    public static final int MIN_TOLERANCE = 3;
    public static final int MAX_TOLERANCE = 10;
    public static final int SOBER_TICKS = 30 * 20;
    public static final int LEVELS_PER_TOLERANCE = 10;

    private AlcoholRules() {}

    public static int tolerance(int value) {
        return Math.max(MIN_TOLERANCE, Math.min(MAX_TOLERANCE, value));
    }

    public static boolean canDrink(int alcohol, int tolerance) {
        return alcohol < tolerance(tolerance);
    }
}
