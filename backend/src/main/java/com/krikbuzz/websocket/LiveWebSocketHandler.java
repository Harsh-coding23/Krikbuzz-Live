package com.krikbuzz.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.krikbuzz.dto.MatchDtos.BallResponse;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.MatchRepository;
import java.net.URI;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class LiveWebSocketHandler extends TextWebSocketHandler {
    private static final Logger logger = LoggerFactory.getLogger(LiveWebSocketHandler.class);
    private final ObjectMapper objectMapper;
    private final BallRepository balls;
    private final MatchRepository matches;
    private final Map<String, Map<String, WebSocketSession>> sessionsByMatch = new ConcurrentHashMap<>();
    private final Map<String, TreeMap<Long, BallResponse>> pendingByMatch = new ConcurrentHashMap<>();
    private final Map<String, Long> nextSequenceByMatch = new ConcurrentHashMap<>();

    public LiveWebSocketHandler(ObjectMapper objectMapper, BallRepository balls, MatchRepository matches) {
        this.objectMapper = objectMapper;
        this.balls = balls;
        this.matches = matches;
    }

    @PostConstruct
    public void initializeSequences() {
        for (var match : matches.findAll()) {
            nextSequenceByMatch.put(match.getId(), balls.findTopByMatch_IdOrderBySequenceNumberDesc(match.getId())
                .map(ball -> ball.getSequenceNumber() + 1).orElse(1L));
        }
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Map<String, String> query = queryParameters(session.getUri());
        String matchId = query.get("matchId");
        if (matchId == null || !matches.existsById(matchId)) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }
        long since;
        try {
            since = Long.parseLong(query.getOrDefault("since", "0"));
            if (since < 0) throw new NumberFormatException();
        } catch (NumberFormatException exception) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }

        synchronized (this) {
            session.getAttributes().put("matchId", matchId);
            sessionsByMatch.computeIfAbsent(matchId, ignored -> new ConcurrentHashMap<>())
                .put(session.getId(), session);
            for (BallResponse ball : balls.findByMatch_IdAndSequenceNumberGreaterThanOrderBySequenceNumberAsc(matchId, since)
                    .stream().map(com.krikbuzz.dto.MatchDtos.BallResponse::from).toList()) {
                session.sendMessage(new TextMessage(objectMapper.writeValueAsString(ballEvent(ball))));
            }
            nextSequenceByMatch.computeIfAbsent(matchId, id ->
                balls.findTopByMatch_IdOrderBySequenceNumberDesc(id).map(ball -> ball.getSequenceNumber() + 1).orElse(1L));
        }
    }

    public synchronized void broadcastBall(BallResponse ball) {
        String matchId = ball.matchId();
        long expected = nextSequenceByMatch.computeIfAbsent(matchId, id -> ball.seq());
        pendingByMatch.computeIfAbsent(matchId, ignored -> new TreeMap<>()).put(ball.seq(), ball);
        TreeMap<Long, BallResponse> pending = pendingByMatch.get(matchId);
        while (pending.containsKey(expected)) {
            BallResponse next = pending.remove(expected);
            sendToMatch(matchId, ballEvent(next));
            expected++;
        }
        nextSequenceByMatch.put(matchId, expected);
    }

    public synchronized void broadcastChat(String matchId, Object message) {
        try {
            sendToMatch(matchId, Map.of("type", "chat", "message", message));
        } catch (RuntimeException exception) {
            logger.error("Unable to broadcast chat message for match {}", matchId, exception);
            throw exception;
        }
    }

    public synchronized void broadcastCommentary(BallResponse ball) {
        sendToMatch(ball.matchId(), Map.of("type", "commentary", "seq", ball.seq(),
            "commentary", ball.commentary()));
    }

    public synchronized void broadcastLeaderboard(String matchId, Object rows) {
        sendToMatch(matchId, Map.of("type", "leaderboard", "rows", rows));
    }

    private Map<String, Object> ballEvent(BallResponse ball) {
        return Map.ofEntries(Map.entry("type", "ball"), Map.entry("seq", ball.seq()),
            Map.entry("matchId", ball.matchId()), Map.entry("innings", ball.innings()),
            Map.entry("over", ball.over()), Map.entry("ball", ball.ball()),
            Map.entry("batter", ball.batter()), Map.entry("bowler", ball.bowler()),
            Map.entry("runs", ball.runs()), Map.entry("extras", ball.extras()),
            Map.entry("extraType", ball.extraType() == null ? "" : ball.extraType()),
            Map.entry("wicket", ball.wicket()),
            Map.entry("wicketType", ball.wicketType() == null ? "" : ball.wicketType()),
            Map.entry("commentary", ball.commentary()), Map.entry("timestamp", ball.timestamp()),
            Map.entry("totalRuns", ball.totalRuns()), Map.entry("wickets", ball.wickets()),
            Map.entry("legalBalls", ball.legalBalls()), Map.entry("currentRunRate", ball.currentRunRate()),
            Map.entry("battingTeam", ball.battingTeam()), Map.entry("bowlingTeam", ball.bowlingTeam()));
    }

    private void sendToMatch(String matchId, Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            var clients = sessionsByMatch.getOrDefault(matchId, Map.of());
            for (WebSocketSession session : clients.values()) {
                if (!session.isOpen()) {
                    clients.remove(session.getId());
                    continue;
                }
                try {
                    session.sendMessage(new TextMessage(json));
                } catch (Exception exception) {
                    logger.warn("Removing disconnected WebSocket session {}", session.getId());
                    clients.remove(session.getId());
                }
            }
        } catch (com.fasterxml.jackson.core.JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize WebSocket event", exception);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Object matchId = session.getAttributes().get("matchId");
        if (matchId != null) {
            Map<String, WebSocketSession> clients = sessionsByMatch.get(matchId.toString());
            if (clients != null) clients.remove(session.getId());
        }
    }

    private Map<String, String> queryParameters(URI uri) {
        Map<String, String> result = new java.util.HashMap<>();
        if (uri == null || uri.getQuery() == null) return result;
        for (String pair : uri.getQuery().split("&")) {
            String[] parts = pair.split("=", 2);
            result.put(java.net.URLDecoder.decode(parts[0], java.nio.charset.StandardCharsets.UTF_8),
                parts.length == 2 ? java.net.URLDecoder.decode(parts[1], java.nio.charset.StandardCharsets.UTF_8) : "");
        }
        return result;
    }
}
