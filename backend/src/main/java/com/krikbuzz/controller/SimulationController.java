package com.krikbuzz.controller;

import com.krikbuzz.dto.MatchDtos;
import com.krikbuzz.service.BallService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches/{id}/simulate")
public class SimulationController {
    private final BallService balls;
    public SimulationController(BallService balls) { this.balls = balls; }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public MatchDtos.BallResponse simulate(@PathVariable String id) { return balls.simulateOne(id); }
}
