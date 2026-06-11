package com.example.demo;

/**
 * 前5走の1レース分のデータ
 */
public class PastRace {
    private String date;        // 日付（例: "12/27"）
    private String venue;       // 開催地（例: "川口"）
    private String raceNo;      // レース番号（例: "11R"）
    private String condition;   // 走路状況（良/湿）
    private int handicap;       // ハンデ（m）
    private int rank;           // 着順
    private double raceTime;    // 走破タイム
    private double trialTime;   // 試走タイム
    private double startTime;   // ST（スタートタイム）

    public PastRace(String date, String venue, String raceNo, String condition,
                    int handicap, int rank, double raceTime, double trialTime, double startTime) {
        this.date = date;
        this.venue = venue;
        this.raceNo = raceNo;
        this.condition = condition;
        this.handicap = handicap;
        this.rank = rank;
        this.raceTime = raceTime;
        this.trialTime = trialTime;
        this.startTime = startTime;
    }

    public String getDate() {
        return date;
    }

    public String getVenue() {
        return venue;
    }

    public String getRaceNo() {
        return raceNo;
    }

    public String getCondition() {
        return condition;
    }

    public int getHandicap() {
        return handicap;
    }

    public int getRank() {
        return rank;
    }

    public double getRaceTime() {
        return raceTime;
    }

    public double getTrialTime() {
        return trialTime;
    }

    public double getStartTime() {
        return startTime;
    }

    /**
     * 表示用の場所・レース番号
     */
    public String getVenueRace() {
        return venue + raceNo;
    }
}
