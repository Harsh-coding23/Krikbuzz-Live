package com.krikbuzz.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class PredictionBucketTest {
    @Test
    void mapsBoundaryRunsToTheCorrectPredictionBucket() {
        assertEquals(PredictionBucket.ZERO_TO_FIVE, PredictionBucket.forRuns(5));
        assertEquals(PredictionBucket.SIX_TO_TEN, PredictionBucket.forRuns(6));
        assertEquals(PredictionBucket.SIX_TO_TEN, PredictionBucket.forRuns(10));
        assertEquals(PredictionBucket.ELEVEN_PLUS, PredictionBucket.forRuns(11));
    }

    @Test
    void usesTheDocumentedApiLabels() {
        assertEquals(PredictionBucket.SIX_TO_TEN, PredictionBucket.fromApiValue("6-10"));
        assertEquals("11+", PredictionBucket.ELEVEN_PLUS.toApiValue());
    }
}
