package com.krikbuzz.simulator;

import com.krikbuzz.service.PredictionService;
import com.krikbuzz.websocket.LiveWebSocketHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class LeaderboardEventListener {
    private final PredictionService predictions;
    private final LiveWebSocketHandler websocket;

    public LeaderboardEventListener(PredictionService predictions, LiveWebSocketHandler websocket) {
        this.predictions = predictions;
        this.websocket = websocket;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onLeaderboardUpdated(LeaderboardUpdatedEvent event) {
        websocket.broadcastLeaderboard(event.matchId(), predictions.leaderboard(event.matchId()));
    }
}
