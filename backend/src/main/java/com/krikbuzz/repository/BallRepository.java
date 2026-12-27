package com.krikbuzz.repository;

import com.krikbuzz.entity.Ball;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BallRepository extends JpaRepository<Ball, Long> {
    List<Ball> findByMatch_IdAndSequenceNumberGreaterThanOrderBySequenceNumberAsc(String matchId, long sequence);
    List<Ball> findByMatch_IdAndInningsAndOverNumberOrderBySequenceNumberAsc(String matchId, int innings, int overNumber);
    Optional<Ball> findByMatch_IdAndSequenceNumber(String matchId, long sequence);
    Optional<Ball> findTopByMatch_IdOrderBySequenceNumberDesc(String matchId);
    List<Ball> findTop2ByMatch_IdAndInningsOrderBySequenceNumberDesc(String matchId, int innings);
    long countByMatch_IdAndInnings(String matchId, int innings);
    long countByMatch_IdAndInningsAndWicketTrue(String matchId, int innings);
    List<Ball> findByMatch_IdOrderBySequenceNumberAsc(String matchId);
}
