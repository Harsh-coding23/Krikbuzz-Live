package com.krikbuzz.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "balls", uniqueConstraints = @UniqueConstraint(columnNames = {"match_id", "sequence_number"}))
public class Ball {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false)
    private CricketMatch match;
    @Column(name = "sequence_number", nullable = false)
    private long sequenceNumber;
    @Column(nullable = false)
    private int innings;
    @Column(name = "over_number", nullable = false)
    private int overNumber;
    @Column(name = "ball_number", nullable = false)
    private int ballNumber;
    @Column(nullable = false, length = 80)
    private String batter;
    @Column(nullable = false, length = 80)
    private String bowler;
    @Column(nullable = false)
    private int runs;
    @Column(nullable = false)
    private int extras;
    @Column(length = 20)
    private String extraType;
    @Column(nullable = false)
    private boolean wicket;
    @Column(length = 30)
    private String wicketType;
    @Column(nullable = false, length = 300)
    private String commentary;
    @Column(nullable = false)
    private Instant timestamp = Instant.now();

    protected Ball() {}

    public Ball(CricketMatch match, long sequenceNumber, int innings, int overNumber, int ballNumber,
                String batter, String bowler, int runs, int extras, String extraType,
                boolean wicket, String wicketType, String commentary) {
        this.match = match;
        this.sequenceNumber = sequenceNumber;
        this.innings = innings;
        this.overNumber = overNumber;
        this.ballNumber = ballNumber;
        this.batter = batter;
        this.bowler = bowler;
        this.runs = runs;
        this.extras = extras;
        this.extraType = extraType;
        this.wicket = wicket;
        this.wicketType = wicketType;
        this.commentary = commentary;
        this.timestamp = Instant.now();
    }

    public Long getId() { return id; }
    public CricketMatch getMatch() { return match; }
    public long getSequenceNumber() { return sequenceNumber; }
    public int getInnings() { return innings; }
    public int getOverNumber() { return overNumber; }
    public int getBallNumber() { return ballNumber; }
    public String getBatter() { return batter; }
    public String getBowler() { return bowler; }
    public int getRuns() { return runs; }
    public int getExtras() { return extras; }
    public String getExtraType() { return extraType; }
    public boolean isWicket() { return wicket; }
    public String getWicketType() { return wicketType; }
    public String getCommentary() { return commentary; }
    public Instant getTimestamp() { return timestamp; }
    public void setCommentary(String commentary) { this.commentary = commentary; }
}
