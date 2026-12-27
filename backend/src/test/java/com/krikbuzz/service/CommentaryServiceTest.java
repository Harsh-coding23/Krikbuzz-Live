package com.krikbuzz.service;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.krikbuzz.dto.MatchDtos.BallResponse;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.websocket.LiveWebSocketHandler;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class CommentaryServiceTest {
    @Test
    void limitsGeminiCommentaryRequestsDuringCooldown() {
        BallRepository balls = mock(BallRepository.class);
        when(balls.findByMatch_IdAndSequenceNumberGreaterThanOrderBySequenceNumberAsc(anyString(), anyLong()))
            .thenReturn(List.of());
        GeminiService gemini = mock(GeminiService.class);
        CommentaryService service = new CommentaryService(balls, gemini, mock(LiveWebSocketHandler.class));

        service.generateAfterBroadcast(ball(1));
        service.generateAfterBroadcast(ball(2));

        verify(gemini, times(1)).commentary(anyString(), anyString());
    }

    private BallResponse ball(long sequence) {
        return new BallResponse(sequence, "demo", 1, 1, (int) sequence, "Batter", "Bowler",
            1, 0, null, false, null, null, Instant.EPOCH, (int) sequence, 0, (int) sequence,
            1.0, "India", "Australia");
    }
}
