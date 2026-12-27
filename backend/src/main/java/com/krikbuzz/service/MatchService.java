package com.krikbuzz.service;

import com.krikbuzz.dto.MatchDtos;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.MatchRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MatchService {
    private final MatchRepository matches;
    private final BallRepository balls;

    public MatchService(MatchRepository matches, BallRepository balls) {
        this.matches = matches;
        this.balls = balls;
    }

    @Transactional(readOnly = true)
    public List<MatchDtos.MatchResponse> allMatches() {
        return matches.findAll().stream().map(match -> {
            var recentDeliveries = balls.findTop2ByMatch_IdAndInningsOrderBySequenceNumberDesc(
                match.getId(), match.getCurrentInnings());
            int predictionOver = recentDeliveries.isEmpty() ? 1 : recentDeliveries.get(0).getOverNumber() + 1;
            String batter = recentDeliveries.isEmpty() ? "—" : recentDeliveries.get(0).getBatter();
            String partner = recentDeliveries.size() < 2 ? "—" : recentDeliveries.get(1).getBatter();
            String bowler = recentDeliveries.isEmpty() ? "—" : recentDeliveries.get(0).getBowler();
            return MatchDtos.MatchResponse.from(match, predictionOver, batter, partner, bowler);
        }).toList();
    }

    @Transactional(readOnly = true)
    public MatchDtos.BallsResponse ballHistory(String matchId, long since) {
        if (since < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "since must be zero or greater");
        if (!matches.existsById(matchId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found");
        return new MatchDtos.BallsResponse(balls.findByMatch_IdAndSequenceNumberGreaterThanOrderBySequenceNumberAsc(
            matchId, since).stream().map(MatchDtos.BallResponse::from).toList());
    }
}
