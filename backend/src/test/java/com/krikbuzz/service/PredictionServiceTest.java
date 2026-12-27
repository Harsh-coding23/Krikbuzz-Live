package com.krikbuzz.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import com.krikbuzz.entity.Ball;
import com.krikbuzz.entity.CricketMatch;
import com.krikbuzz.entity.FanUser;
import com.krikbuzz.entity.Prediction;
import com.krikbuzz.entity.PredictionBucket;
import com.krikbuzz.entity.Role;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.repository.PredictionRepository;
import com.krikbuzz.repository.UserRepository;
import com.krikbuzz.simulator.LeaderboardUpdatedEvent;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.ApplicationEventPublisher;

class PredictionServiceTest {
    @Test
    void scoresExactAdjacentAndDistantPredictionBuckets() {
        BallRepository balls = Mockito.mock(BallRepository.class);
        PredictionRepository predictions = Mockito.mock(PredictionRepository.class);
        CricketMatch match = new CricketMatch("demo", "India", "Australia");
        Ball delivery = new Ball(match, 1, 1, 1, 1, "Batter", "Bowler",
            4, 0, null, false, null, "Four");
        FanUser exactUser = new FanUser("Exact", "exact@test.local", "hash", Role.FAN);
        FanUser adjacentUser = new FanUser("Adjacent", "adjacent@test.local", "hash", Role.FAN);
        FanUser distantUser = new FanUser("Distant", "distant@test.local", "hash", Role.FAN);
        Prediction exact = new Prediction(exactUser, match, 1, 1, PredictionBucket.ZERO_TO_FIVE);
        Prediction adjacent = new Prediction(adjacentUser, match, 1, 1, PredictionBucket.SIX_TO_TEN);
        Prediction distant = new Prediction(distantUser, match, 1, 1, PredictionBucket.ELEVEN_PLUS);
        when(balls.findByMatch_IdAndInningsAndOverNumberOrderBySequenceNumberAsc("demo", 1, 1))
            .thenReturn(List.of(delivery));
        when(predictions.findByMatch_IdAndInningsAndOverNumber("demo", 1, 1))
            .thenReturn(List.of(exact, adjacent, distant));

        ApplicationEventPublisher events = Mockito.mock(ApplicationEventPublisher.class);
        PredictionService service = new PredictionService(predictions, Mockito.mock(MatchRepository.class),
            Mockito.mock(UserRepository.class), balls, events);
        service.scoreCompletedOver("demo", 1, 1);

        assertEquals(10, exact.getPoints());
        assertEquals(3, adjacent.getPoints());
        assertEquals(0, distant.getPoints());
        verify(events).publishEvent(any(LeaderboardUpdatedEvent.class));
    }
}
