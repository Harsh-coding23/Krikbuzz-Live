package com.krikbuzz.service;

import com.krikbuzz.dto.PredictionDtos;
import com.krikbuzz.entity.CricketMatch;
import com.krikbuzz.entity.FanUser;
import com.krikbuzz.entity.Prediction;
import com.krikbuzz.entity.PredictionBucket;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.repository.PredictionRepository;
import com.krikbuzz.repository.UserRepository;
import com.krikbuzz.simulator.LeaderboardUpdatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PredictionService {
    private final PredictionRepository predictions;
    private final MatchRepository matches;
    private final UserRepository users;
    private final BallRepository balls;
    private final ApplicationEventPublisher events;

    public PredictionService(PredictionRepository predictions, MatchRepository matches,
                             UserRepository users, BallRepository balls, ApplicationEventPublisher events) {
        this.predictions = predictions;
        this.matches = matches;
        this.users = users;
        this.balls = balls;
        this.events = events;
    }

    @Transactional
    public PredictionDtos.Response submit(String matchId, String email, PredictionDtos.Request request) {
        CricketMatch match = matches.findByIdForUpdate(matchId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found"));
        FanUser user = users.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        if (match.getWickets() >= 10) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The innings has ended");
        }
        if (request.innings() != match.getCurrentInnings()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Predictions are only open for the current innings");
        }
        int predictionOver = balls.findTopByMatch_IdOrderBySequenceNumberDesc(matchId)
            .filter(ball -> ball.getInnings() == match.getCurrentInnings())
            .map(ball -> ball.getOverNumber() + 1).orElse(1);
        if (request.over() != predictionOver) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Predictions are only open for the next over (" + predictionOver + ")");
        }
        if (predictions.existsByUser_IdAndMatch_IdAndInningsAndOverNumber(
                user.getId(), matchId, request.innings(), request.over())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You have already predicted this over");
        }
        PredictionBucket bucket;
        try {
            bucket = PredictionBucket.fromApiValue(request.bucket());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
        predictions.save(new Prediction(user, match, request.innings(), request.over(), bucket));
        return PredictionDtos.Response.accepted(request.innings(), request.over(), bucket);
    }

    @Transactional
    public void scoreCompletedOver(String matchId, int innings, int over) {
        int actualRuns = balls.findByMatch_IdAndInningsAndOverNumberOrderBySequenceNumberAsc(matchId, innings, over)
            .stream().mapToInt(ball -> ball.getRuns() + ball.getExtras()).sum();
        PredictionBucket actual = PredictionBucket.forRuns(actualRuns);
        var overPredictions = predictions.findByMatch_IdAndInningsAndOverNumber(matchId, innings, over);
        for (Prediction prediction : overPredictions) {
            int distance = Math.abs(prediction.getPredictedBucket().ordinal() - actual.ordinal());
            prediction.setPoints(distance == 0 ? 10 : distance == 1 ? 3 : 0);
        }
        if (!overPredictions.isEmpty()) events.publishEvent(new LeaderboardUpdatedEvent(matchId));
    }

    @Transactional(readOnly = true)
    public java.util.List<Map<String, Object>> leaderboard(String matchId) {
        if (!matches.existsById(matchId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found");
        Map<Long, Map<String, Object>> totals = new LinkedHashMap<>();
        for (Prediction prediction : predictions.findByMatch_Id(matchId)) {
            Long userId = prediction.getUser().getId();
            Map<String, Object> row = totals.computeIfAbsent(userId, ignored -> {
                Map<String, Object> created = new LinkedHashMap<>();
                created.put("username", prediction.getUser().getName());
                created.put("points", 0);
                created.put("correctPredictions", 0);
                created.put("predictions", 0);
                return created;
            });
            row.put("points", (int) row.get("points") + prediction.getPoints());
            row.put("predictions", (int) row.get("predictions") + 1);
            if (prediction.getPoints() == 10) {
                row.put("correctPredictions", (int) row.get("correctPredictions") + 1);
            }
        }
        var sorted = totals.values().stream()
            .sorted(Comparator.<Map<String, Object>>comparingInt(row -> (int) row.get("points")).reversed()
                .thenComparing(row -> row.get("username").toString()))
            .toList();
        for (int index = 0; index < sorted.size(); index++) sorted.get(index).put("rank", index + 1);
        return sorted;
    }
}
