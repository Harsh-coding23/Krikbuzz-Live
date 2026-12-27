package com.krikbuzz.dto;

import com.krikbuzz.entity.PredictionBucket;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public final class PredictionDtos {
    private PredictionDtos() {}
    public record Request(@Min(1) int innings, @Min(1) int over, @NotBlank String bucket) {}
    public record Response(String status, int innings, int over, String bucket) {
        public static Response accepted(int innings, int over, PredictionBucket bucket) {
            return new Response("accepted", innings, over, bucket.toApiValue());
        }
    }
}
