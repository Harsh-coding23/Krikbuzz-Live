package com.krikbuzz.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "predictions", uniqueConstraints =
    @UniqueConstraint(columnNames = {"user_id", "match_id", "innings", "over_number"}))
public class Prediction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private FanUser user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false)
    private CricketMatch match;
    @Column(nullable = false)
    private int innings;
    @Column(name = "over_number", nullable = false)
    private int overNumber;
    @Enumerated(EnumType.STRING)
    @Column(name = "predicted_bucket", nullable = false)
    private PredictionBucket predictedBucket;
    @Column(nullable = false)
    private int points;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Prediction() {}
    public Prediction(FanUser user, CricketMatch match, int innings, int overNumber, PredictionBucket bucket) {
        this.user = user; this.match = match; this.innings = innings; this.overNumber = overNumber;
        this.predictedBucket = bucket; this.createdAt = Instant.now();
    }
    public Long getId() { return id; }
    public FanUser getUser() { return user; }
    public CricketMatch getMatch() { return match; }
    public int getInnings() { return innings; }
    public int getOverNumber() { return overNumber; }
    public PredictionBucket getPredictedBucket() { return predictedBucket; }
    public int getPoints() { return points; }
    public Instant getCreatedAt() { return createdAt; }
    public void setPoints(int points) { this.points = points; }
}
