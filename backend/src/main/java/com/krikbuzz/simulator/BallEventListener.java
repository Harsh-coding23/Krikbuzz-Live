package com.krikbuzz.simulator;

import com.krikbuzz.service.CommentaryService;
import com.krikbuzz.websocket.LiveWebSocketHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class BallEventListener {
    private final LiveWebSocketHandler websocket;
    private final CommentaryService commentary;

    public BallEventListener(LiveWebSocketHandler websocket, CommentaryService commentary) {
        this.websocket = websocket;
        this.commentary = commentary;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onDelivery(BallCreatedEvent event) {
        websocket.broadcastBall(event.ball());
        commentary.generateAfterBroadcast(event.ball());
    }
}
