package com.krikbuzz.repository;

import com.krikbuzz.entity.ChatMessage;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    long countByUser_IdAndTimestampAfter(Long userId, Instant timestamp);
    List<ChatMessage> findTop100ByMatch_IdOrderByTimestampDesc(String matchId);
}
