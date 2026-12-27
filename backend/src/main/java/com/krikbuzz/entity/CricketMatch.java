package com.krikbuzz.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "matches")
public class CricketMatch {
    @Id
    @Column(length = 40)
    private String id;
    @Column(nullable = false, length = 80)
    private String team1;
    @Column(nullable = false, length = 80)
    private String team2;
    @Column(nullable = false, length = 24)
    private String status;
    @Column(nullable = false)
    private int currentInnings;
    @Column(nullable = false)
    private int totalRuns;
    @Column(nullable = false)
    private int wickets;
    @Column(nullable = false)
    private int legalBalls;
    @Column(nullable = false)
    private double currentRunRate;
    @Version
    private long version;

    protected CricketMatch() {}

    public CricketMatch(String id, String team1, String team2) {
        this.id = id;
        this.team1 = team1;
        this.team2 = team2;
        this.status = "LIVE";
        this.currentInnings = 1;
    }

    public String getId() { return id; }
    public String getTeam1() { return team1; }
    public String getTeam2() { return team2; }
    public String getStatus() { return status; }
    public int getCurrentInnings() { return currentInnings; }
    public int getTotalRuns() { return totalRuns; }
    public int getWickets() { return wickets; }
    public int getLegalBalls() { return legalBalls; }
    public double getCurrentRunRate() { return currentRunRate; }
    public String battingTeam() { return currentInnings % 2 == 1 ? team1 : team2; }
    public String bowlingTeam() { return currentInnings % 2 == 1 ? team2 : team1; }

    public void addRuns(int runs) { totalRuns += runs; }
    public void addWicket() { wickets++; }
    public void addLegalBall() { legalBalls++; }
    public void updateRunRate() {
        currentRunRate = legalBalls == 0 ? 0 : (double) totalRuns * 6 / legalBalls;
    }
    public void startNextInnings() {
        currentInnings++;
        wickets = 0;
        legalBalls = 0;
        totalRuns = 0;
        currentRunRate = 0;
    }
}
