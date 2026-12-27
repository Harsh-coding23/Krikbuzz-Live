package com.krikbuzz.controller;

import com.krikbuzz.dto.MatchDtos;
import com.krikbuzz.service.MatchService;
import com.krikbuzz.service.PredictionService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches")
public class MatchController {
    private final MatchService matches;
    private final PredictionService predictions;
    public MatchController(MatchService matches, PredictionService predictions) {
        this.matches = matches; this.predictions = predictions;
    }

    @GetMapping
    public List<MatchDtos.MatchResponse> all() { return matches.allMatches(); }

    @GetMapping("/{id}/balls")
    public MatchDtos.BallsResponse balls(@PathVariable String id,
                                         @RequestParam(defaultValue = "0") long since) {
        return matches.ballHistory(id, since);
    }

    @GetMapping("/{id}/leaderboard")
    public List<Map<String, Object>> leaderboard(@PathVariable String id) {
        return predictions.leaderboard(id);
    }
}
