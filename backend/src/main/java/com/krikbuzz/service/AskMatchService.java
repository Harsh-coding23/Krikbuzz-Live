package com.krikbuzz.service;

import com.krikbuzz.dto.ChatDtos;
import com.krikbuzz.entity.Ball;
import com.krikbuzz.entity.CricketMatch;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.MatchRepository;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AskMatchService {
    public static final String INSUFFICIENT_DATA = "I don't have enough match data to answer that question.";
    private final MatchRepository matches;
    private final BallRepository balls;
    private final GeminiService gemini;

    public AskMatchService(MatchRepository matches, BallRepository balls, GeminiService gemini) {
        this.matches = matches;
        this.balls = balls;
        this.gemini = gemini;
    }

    @Transactional(readOnly = true)
    public ChatDtos.AskResponse ask(String matchId, String question) {
        CricketMatch match = matches.findById(matchId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found"));
        var deliveries = balls.findByMatch_IdOrderBySequenceNumberAsc(matchId);
        if (deliveries.isEmpty()) return new ChatDtos.AskResponse(INSUFFICIENT_DATA);

        String normalized = question.toLowerCase();
        String fact;
        if (normalized.contains("top scorer") || normalized.contains("top-scoring") || normalized.contains("most runs")) {
            Map<String, Integer> batterRuns = deliveries.stream().collect(Collectors.groupingBy(
                Ball::getBatter, Collectors.summingInt(Ball::getRuns)));
            var leader = batterRuns.entrySet().stream()
                .max(Map.Entry.<String, Integer>comparingByValue().thenComparing(Map.Entry::getKey));
            if (leader.isEmpty()) return new ChatDtos.AskResponse(INSUFFICIENT_DATA);
            fact = leader.get().getKey() + " is the top scorer with " + leader.get().getValue() + " batter runs.";
        } else if (normalized.contains("wicket")) {
            fact = match.getWickets() + " wickets have fallen in innings " + match.getCurrentInnings() + ".";
        } else if (normalized.contains("run rate") || normalized.contains("runrate")) {
            fact = String.format(java.util.Locale.ROOT, "The current run rate is %.2f.", match.getCurrentRunRate());
        } else if (normalized.contains("last over")) {
            Ball latest = deliveries.get(deliveries.size() - 1);
            int runs = deliveries.stream().filter(ball -> ball.getInnings() == latest.getInnings()
                && ball.getOverNumber() == latest.getOverNumber())
                .mapToInt(ball -> ball.getRuns() + ball.getExtras()).sum();
            fact = "The latest over in the delivery data is innings " + latest.getInnings() + ", over "
                + latest.getOverNumber() + ", and it has produced " + runs + " runs so far.";
        } else if (normalized.contains("currently batting") || normalized.contains("who is batting")) {
            Ball latest = deliveries.get(deliveries.size() - 1);
            fact = latest.getBatter() + " faced the most recent delivery for " + match.battingTeam() + ".";
        } else if (normalized.contains("six")) {
            long sixes = deliveries.stream().filter(ball -> ball.getRuns() == 6).count();
            fact = "There have been " + sixes + " sixes in the recorded deliveries.";
        } else if (normalized.contains("score") || normalized.contains("runs")) {
            fact = match.battingTeam() + " have scored " + match.getTotalRuns() + " runs for "
                + match.getWickets() + " wickets in innings " + match.getCurrentInnings() + ".";
        } else {
            return new ChatDtos.AskResponse(INSUFFICIENT_DATA);
        }
        String answer = gemini.generate("Answer the fan using only this match fact. Do not add any other numbers, " +
            "players, or statistics. Be concise. Question: " + question + "\nVerified match fact: " + fact);
        return new ChatDtos.AskResponse(answer == null || answer.isBlank() ? fact : answer);
    }
}
