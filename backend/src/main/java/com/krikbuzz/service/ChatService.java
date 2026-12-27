package com.krikbuzz.service;

import com.krikbuzz.dto.ChatDtos;
import com.krikbuzz.entity.ChatMessage;
import com.krikbuzz.entity.FanUser;
import com.krikbuzz.repository.ChatMessageRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.repository.UserRepository;
import com.krikbuzz.websocket.LiveWebSocketHandler;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ChatService {
    private final ChatMessageRepository messages;
    private final MatchRepository matches;
    private final UserRepository users;
    private final GeminiService gemini;
    private final LiveWebSocketHandler websocket;

    public ChatService(ChatMessageRepository messages, MatchRepository matches, UserRepository users,
                       GeminiService gemini, LiveWebSocketHandler websocket) {
        this.messages = messages;
        this.matches = matches;
        this.users = users;
        this.gemini = gemini;
        this.websocket = websocket;
    }

    @Transactional
    public synchronized ChatDtos.Message send(String matchId, String email, String text) {
        var match = matches.findById(matchId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found"));
        FanUser user = users.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        if (gemini.isAbusive(text)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Message did not pass chat moderation");
        }
        if (messages.countByUser_IdAndTimestampAfter(user.getId(), Instant.now().minusSeconds(10)) >= 5) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Chat limit is five messages per 10 seconds");
        }
        ChatMessage saved = messages.save(new ChatMessage(user, match, text.trim()));
        ChatDtos.Message response = new ChatDtos.Message(saved.getId(), saved.getUsername(),
            saved.getText(), saved.getTimestamp());
        websocket.broadcastChat(matchId, response);
        return response;
    }

    @Transactional(readOnly = true)
    public List<ChatDtos.Message> history(String matchId) {
        if (!matches.existsById(matchId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found");
        return messages.findTop100ByMatch_IdOrderByTimestampDesc(matchId).stream()
            .sorted(java.util.Comparator.comparing(ChatMessage::getTimestamp))
            .map(message -> new ChatDtos.Message(message.getId(), message.getUsername(),
                message.getText(), message.getTimestamp())).toList();
    }
}
