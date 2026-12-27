package com.krikbuzz.entity;

public enum PredictionBucket {
    ZERO_TO_FIVE,
    SIX_TO_TEN,
    ELEVEN_PLUS;

    public static PredictionBucket fromApiValue(String value) {
        return switch (value) {
            case "0-5" -> ZERO_TO_FIVE;
            case "6-10" -> SIX_TO_TEN;
            case "11+" -> ELEVEN_PLUS;
            default -> throw new IllegalArgumentException("Bucket must be 0-5, 6-10, or 11+");
        };
    }

    public String toApiValue() {
        return switch (this) {
            case ZERO_TO_FIVE -> "0-5";
            case SIX_TO_TEN -> "6-10";
            case ELEVEN_PLUS -> "11+";
        };
    }

    public static PredictionBucket forRuns(int runs) {
        if (runs <= 5) return ZERO_TO_FIVE;
        if (runs <= 10) return SIX_TO_TEN;
        return ELEVEN_PLUS;
    }
}
