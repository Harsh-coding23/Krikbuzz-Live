package com.krikbuzz.service;

import com.krikbuzz.dto.MatchDtos.BallResponse;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.websocket.LiveWebSocketHandler;
import java.util.concurrent.TimeUnit;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentaryService {
    private static final long AI_COMMENTARY_INTERVAL_NANOS = TimeUnit.HOURS.toNanos(2);
    private final BallRepository balls;
    private final GeminiService gemini;
    private final LiveWebSocketHandler websocket;
    private long lastAiCommentaryNanos;
    private boolean hasGeneratedAiCommentary;

    public CommentaryService(BallRepository balls, GeminiService gemini, LiveWebSocketHandler websocket) {
        this.balls = balls;
        this.gemini = gemini;
        this.websocket = websocket;
    }

    @Async
    @Transactional
    public void generateAfterBroadcast(BallResponse ball) {
        String fallback = fallback(ball);
        String prompt = "Write one short cricket commentary sentence using only these facts. " +
            "Do not invent player actions or details. Batter=" + ball.batter() + ", bowler=" + ball.bowler() +
            ", batter runs=" + ball.runs() + ", extras=" + ball.extras() + ", extra type=" + ball.extraType() +
            ", wicket=" + ball.wicket() + ", wicket type=" + ball.wicketType() + ".";
        String commentary = shouldGenerateAiCommentary() ? gemini.commentary(prompt, fallback) : fallback;
        balls.findByMatch_IdAndSequenceNumberGreaterThanOrderBySequenceNumberAsc(ball.matchId(), ball.seq() - 1)
            .stream().filter(saved -> saved.getSequenceNumber() == ball.seq()).findFirst()
            .ifPresent(saved -> {
                saved.setCommentary(commentary);
                websocket.broadcastCommentary(new BallResponse(ball.seq(), ball.matchId(), ball.innings(),
                    ball.over(), ball.ball(), ball.batter(), ball.bowler(), ball.runs(), ball.extras(),
                    ball.extraType(), ball.wicket(), ball.wicketType(), commentary, ball.timestamp(),
                    ball.totalRuns(), ball.wickets(), ball.legalBalls(), ball.currentRunRate(),
                    ball.battingTeam(), ball.bowlingTeam()));
            });
    }

    private synchronized boolean shouldGenerateAiCommentary() {
        long now = System.nanoTime();
        if (hasGeneratedAiCommentary && now - lastAiCommentaryNanos < AI_COMMENTARY_INTERVAL_NANOS) return false;
        lastAiCommentaryNanos = now;
        hasGeneratedAiCommentary = true;
        return true;
    }

    private String fallback(BallResponse ball) {
        if (ball.wicket()) return "The batter is dismissed! A wicket falls.";
        if ("WIDE".equals(ball.extraType())) return "Wide ball. An extra run is added.";
        if ("NO_BALL".equals(ball.extraType())) return "No-ball. An extra run is added.";
        return switch (ball.runs()) {
            case 0 -> "A solid defensive shot. No run.";
            case 1 -> "They take a quick single.";
            case 2 -> "Good running between the wickets. Two runs.";
            case 3 -> "Three runs taken with smart running.";
            case 4 -> "Beautifully timed! The ball races to the boundary.";
            case 6 -> "A huge six over the boundary!";
            default -> ball.runs() + " runs scored from the delivery.";
        };
    }
}
