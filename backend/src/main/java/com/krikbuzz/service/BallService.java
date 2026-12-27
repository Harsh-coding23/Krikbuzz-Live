package com.krikbuzz.service;

import com.krikbuzz.dto.MatchDtos;
import com.krikbuzz.entity.Ball;
import com.krikbuzz.entity.CricketMatch;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.simulator.BallCreatedEvent;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BallService {
    private static final List<String> BATTERS = List.of(
        "R. Sharma", "S. Gill", "V. Kohli", "S. Iyer", "K. Rahul", "H. Pandya", "R. Jadeja");
    private static final List<String> BOWLERS = List.of(
        "P. Cummins", "M. Starc", "J. Hazlewood", "A. Zampa", "G. Maxwell");
    private final MatchRepository matches;
    private final BallRepository balls;
    private final PredictionService predictions;
    private final ApplicationEventPublisher events;

    public BallService(MatchRepository matches, BallRepository balls,
                       PredictionService predictions, ApplicationEventPublisher events) {
        this.matches = matches;
        this.balls = balls;
        this.predictions = predictions;
        this.events = events;
    }

    @Transactional
    public MatchDtos.BallResponse simulateOne(String matchId) {
        CricketMatch match = matches.findByIdForUpdate(matchId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found"));
        if (match.getWickets() >= 10) {
            if (match.getLegalBalls() % 6 != 0) {
                balls.findTopByMatch_IdOrderBySequenceNumberDesc(matchId)
                    .filter(lastBall -> lastBall.getInnings() == match.getCurrentInnings())
                    .ifPresent(lastBall -> predictions.scoreCompletedOver(
                        matchId, match.getCurrentInnings(), lastBall.getOverNumber()));
            }
            match.startNextInnings();
        }

        int innings = match.getCurrentInnings();
        int over = match.getLegalBalls() / 6 + 1;
        int ballNumber = match.getLegalBalls() % 6 + 1;
        long sequence = balls.findTopByMatch_IdOrderBySequenceNumberDesc(matchId)
            .map(ball -> ball.getSequenceNumber() + 1).orElse(1L);
        long recentBalls = balls.countByMatch_IdAndInnings(matchId, innings);
        String batter = BATTERS.get((int) (recentBalls % BATTERS.size()));
        String bowler = BOWLERS.get((over - 1) % BOWLERS.size());

        int roll = ThreadLocalRandom.current().nextInt(100);
        int runs = 0;
        int extras = 0;
        String extraType = null;
        boolean wicket = false;
        String wicketType = null;
        boolean legal = true;
        if (roll < 25) {
            runs = 0;
        } else if (roll < 48) {
            runs = 1;
        } else if (roll < 61) {
            runs = 2;
        } else if (roll < 65) {
            runs = 3;
        } else if (roll < 78) {
            runs = 4;
        } else if (roll < 85) {
            runs = 6;
        } else if (roll < 90) {
            wicket = true;
            wicketType = "BOWLED";
        } else if (roll < 93) {
            extras = 1 + ThreadLocalRandom.current().nextInt(2);
            extraType = "WIDE";
            legal = false;
        } else if (roll < 96) {
            extras = 1;
            extraType = "NO_BALL";
            legal = false;
        } else if (roll < 98) {
            extras = 1 + ThreadLocalRandom.current().nextInt(3);
            extraType = "BYE";
        } else {
            extras = 1 + ThreadLocalRandom.current().nextInt(3);
            extraType = "LEG_BYE";
        }

        Ball ball = new Ball(match, sequence, innings, over, ballNumber, batter, bowler, runs, extras,
            extraType, wicket, wicketType, initialCommentary(runs, extras, extraType, wicket));
        match.addRuns(runs + extras);
        if (wicket) match.addWicket();
        if (legal) match.addLegalBall();
        match.updateRunRate();
        Ball saved = balls.saveAndFlush(ball);
        if (legal && match.getLegalBalls() % 6 == 0) predictions.scoreCompletedOver(matchId, innings, over);
        MatchDtos.BallResponse response = MatchDtos.BallResponse.from(saved);
        events.publishEvent(new BallCreatedEvent(response));
        return response;
    }

    private String initialCommentary(int runs, int extras, String extraType, boolean wicket) {
        if (wicket) return "The batter is dismissed! A wicket falls.";
        if ("WIDE".equals(extraType)) return "Wide ball. An extra run is added.";
        if ("NO_BALL".equals(extraType)) return "No-ball. An extra run is added.";
        if ("BYE".equals(extraType)) return "The batters run byes.";
        if ("LEG_BYE".equals(extraType)) return "The batters run leg byes.";
        return switch (runs) {
            case 0 -> "A solid defensive shot. No run.";
            case 1 -> "They take a quick single.";
            case 2 -> "Good running between the wickets. Two runs.";
            case 3 -> "Three runs taken with smart running.";
            case 4 -> "Beautifully timed! The ball races to the boundary.";
            case 6 -> "A huge six over the boundary!";
            default -> (runs + extras) + " runs scored from the delivery.";
        };
    }
}
