package com.krikbuzz.simulator;

import com.krikbuzz.service.BallService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@Component
@ConditionalOnProperty(name = "app.simulator.enabled", havingValue = "true", matchIfMissing = true)
public class DemoMatchSimulator {
    private static final Logger logger = LoggerFactory.getLogger(DemoMatchSimulator.class);
    private final BallService ballService;

    public DemoMatchSimulator(BallService ballService) { this.ballService = ballService; }

    @Scheduled(fixedDelayString = "${app.simulator.delay-ms:3000}",
               initialDelayString = "${app.simulator.initial-delay-ms:2000}")
    public void generateDelivery() {
        try {
            ballService.simulateOne("demo");
        } catch (RuntimeException exception) {
            logger.error("Unable to generate the next demo delivery", exception);
        }
    }
}
