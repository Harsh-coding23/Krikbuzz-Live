package com.krikbuzz.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "chat_messages")
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private FanUser user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false)
    private CricketMatch match;
    @Column(nullable = false, length = 80)
    private String username;
    @Column(nullable = false, length = 500)
    private String text;
    @Column(nullable = false)
    private Instant timestamp = Instant.now();

    protected ChatMessage() {}
    public ChatMessage(FanUser user, CricketMatch match, String text) {
        this.user = user; this.match = match; this.username = user.getName(); this.text = text;
        this.timestamp = Instant.now();
    }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getText() { return text; }
    public Instant getTimestamp() { return timestamp; }
}
