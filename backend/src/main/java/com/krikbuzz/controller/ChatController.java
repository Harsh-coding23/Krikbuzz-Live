package com.krikbuzz.controller;

import com.krikbuzz.dto.ChatDtos;
import com.krikbuzz.service.AskMatchService;
import com.krikbuzz.service.ChatService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches/{id}")
public class ChatController {
    private final ChatService chat;
    private final AskMatchService ask;
    public ChatController(ChatService chat, AskMatchService ask) { this.chat = chat; this.ask = ask; }

    @GetMapping("/chat")
    public List<ChatDtos.Message> history(@PathVariable String id) { return chat.history(id); }

    @PostMapping("/chat")
    public ChatDtos.Message send(@PathVariable String id, Authentication authentication,
                                 @Valid @RequestBody ChatDtos.Request request) {
        return chat.send(id, authentication.getName(), request.text());
    }

    @PostMapping("/ask")
    public ChatDtos.AskResponse ask(@PathVariable String id, @Valid @RequestBody ChatDtos.AskRequest request) {
        return ask.ask(id, request.question());
    }
}
