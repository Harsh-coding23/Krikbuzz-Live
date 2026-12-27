package com.krikbuzz.dto;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.entity.CricketMatch;
import java.time.Instant;

public final class MatchDtos {
    private MatchDtos() {}

    public record MatchResponse(String id, String team1, String team2, String status, int currentInnings,
                                int totalRuns, int wickets, int legalBalls, double currentRunRate,
                                String battingTeam, String bowlingTeam, int over, int ball,
                                int predictionOver, String currentBatter, String battingPartner,
                                String currentBowler) {
        public static MatchResponse from(CricketMatch match, int predictionOver, String currentBatter,
                                         String battingPartner, String currentBowler) {
            return new MatchResponse(match.getId(), match.getTeam1(), match.getTeam2(), match.getStatus(),
                match.getCurrentInnings(), match.getTotalRuns(), match.getWickets(), match.getLegalBalls(),
                match.getCurrentRunRate(), match.battingTeam(), match.bowlingTeam(),
                match.getLegalBalls() / 6 + 1, match.getLegalBalls() % 6 + 1, predictionOver,
                currentBatter, battingPartner, currentBowler);
        }
    }

    public record BallResponse(long seq, String matchId, int innings, int over, int ball, String batter,
                               String bowler, int runs, int extras, String extraType, boolean wicket,
                               String wicketType, String commentary, Instant timestamp, int totalRuns,
                               int wickets, int legalBalls, double currentRunRate, String battingTeam,
                               String bowlingTeam) {
        public static BallResponse from(Ball ball) {
            CricketMatch match = ball.getMatch();
            return new BallResponse(ball.getSequenceNumber(), ball.getMatch().getId(), ball.getInnings(),
                ball.getOverNumber(), ball.getBallNumber(), ball.getBatter(), ball.getBowler(), ball.getRuns(),
                ball.getExtras(), ball.getExtraType(), ball.isWicket(), ball.getWicketType(),
                ball.getCommentary(), ball.getTimestamp(), match.getTotalRuns(), match.getWickets(),
                match.getLegalBalls(), match.getCurrentRunRate(), match.battingTeam(), match.bowlingTeam());
        }
    }
    public record BallsResponse(java.util.List<BallResponse> balls) {}
}
