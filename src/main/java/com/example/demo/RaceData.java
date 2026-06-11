package com.example.demo;

import java.util.ArrayList;
import java.util.List;

public class RaceData {
    private int number;         // 車番
    private String name;        // 選手名
    private String affiliation = ""; // 所属（地区）
    private int handicap;       // ハンデ（例: 0, 10, 20）
    private double trialTime;   // 試走タイム（例: 3.69）
    private double variation;   // 偏差
    private double souteiTime;  // 想定タイム
    private double raceTime;    // 想定レースタイム
    private List<PastRace> pastRaces;  // 前5走
    private RecentStats near10Stats;   // 近10走成績
    private RecentStats near90Stats;   // 近90日成績
    private String goodWinRate2 = ""; // 良走路 2連対率
    private String goodWinRate3 = ""; // 良走路 3連対率
    private String wetWinRate2 = "";  // 湿走路 2連対率
    private String wetWinRate3 = "";  // 湿走路 3連対率

    public RaceData(int number, String name, int handicap, double trialTime,
                    double variation, double souteiTime, double raceTime) {
        this.number = number;
        this.name = name;
        this.handicap = handicap;
        this.trialTime = trialTime;
        this.variation = variation;
        this.souteiTime = souteiTime;
        this.raceTime = raceTime;
        this.pastRaces = new ArrayList<>();
        this.near10Stats = new RecentStats();
        this.near90Stats = new RecentStats();
    }

    public int getNumber() {
        return number;
    }

    public String getName() {
        return name;
    }

    public int getHandicap() {
        return handicap;
    }

    public double getTrialTime() {
        return trialTime;
    }

    public double getVariation() {
        return variation;
    }

    public double getSouteiTime() {
        return souteiTime;
    }

    public double getRaceTime() {
        return raceTime;
    }

    public List<PastRace> getPastRaces() {
        return pastRaces;
    }

    public void setPastRaces(List<PastRace> pastRaces) {
        this.pastRaces = pastRaces;
    }

    public void addPastRace(PastRace pastRace) {
        this.pastRaces.add(pastRace);
    }

    public RecentStats getNear10Stats() {
        return near10Stats;
    }

    public void setNear10Stats(RecentStats near10Stats) {
        this.near10Stats = near10Stats;
    }

    public RecentStats getNear90Stats() {
        return near90Stats;
    }

    public void setNear90Stats(RecentStats near90Stats) {
        this.near90Stats = near90Stats;
    }

    public String getAffiliation() {
        return affiliation;
    }

    public void setAffiliation(String affiliation) {
        this.affiliation = affiliation;
    }

    public String getGoodWinRate2() {
        return goodWinRate2;
    }

    public void setGoodWinRate2(String goodWinRate2) {
        this.goodWinRate2 = goodWinRate2;
    }

    public String getGoodWinRate3() {
        return goodWinRate3;
    }

    public void setGoodWinRate3(String goodWinRate3) {
        this.goodWinRate3 = goodWinRate3;
    }

    public String getWetWinRate2() {
        return wetWinRate2;
    }

    public void setWetWinRate2(String wetWinRate2) {
        this.wetWinRate2 = wetWinRate2;
    }

    public String getWetWinRate3() {
        return wetWinRate3;
    }

    public void setWetWinRate3(String wetWinRate3) {
        this.wetWinRate3 = wetWinRate3;
    }
}
