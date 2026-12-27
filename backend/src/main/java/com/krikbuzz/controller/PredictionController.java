package com.krikbuzz.controller;

import com.krikbuzz.dto.PredictionDtos;
import com.krikbuzz.service.PredictionService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches/{id}/predictions")
public class PredictionController {
    private final PredictionService predictions;
    public PredictionController(PredictionService predictions) { this.predictions = predictions; }

    @PostMapping
    public PredictionDtos.Response submit(@PathVariable String id, Authentication authentication,
                                          @Valid @RequestBody PredictionDtos.Request request) {
        return predictions.submit(id, authentication.getName(), request);
    }
}
