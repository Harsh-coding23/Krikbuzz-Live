package com.krikbuzz.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class ChatDtos {
    private ChatDtos() {}
    public record Request(@NotBlank @Size(max = 500) String text) {}
    public record Message(Long id, String username, String text, Instant timestamp) {}
    public record AskRequest(@NotBlank @Size(max = 500) String question) {}
    public record AskResponse(String answer) {}
}
