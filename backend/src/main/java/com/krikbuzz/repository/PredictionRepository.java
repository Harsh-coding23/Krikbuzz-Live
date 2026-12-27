package com.krikbuzz.repository;

import com.krikbuzz.entity.Prediction;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {
    boolean existsByUser_IdAndMatch_IdAndInningsAndOverNumber(Long userId, String matchId, int innings, int overNumber);
    List<Prediction> findByMatch_IdAndInningsAndOverNumber(String matchId, int innings, int overNumber);
    List<Prediction> findByMatch_Id(String matchId);
    Optional<Prediction> findByIdAndMatch_Id(Long id, String matchId);
}
