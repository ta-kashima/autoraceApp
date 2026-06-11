package com.example.demo;

import java.util.List;

public class RaceInfo {
    private int raceDistance;           // 競争距離
    private String trackCondition;      // 走路状況
    private String trackTemperature;    // 走路温度
    private String weather = "";        // 天候
    private String airTemperature = ""; // 気温
    private String humidity = "";       // 湿度
    private List<RaceData> raceDataList;

    public RaceInfo(int raceDistance, String trackCondition, String trackTemperature, List<RaceData> raceDataList) {
        this.raceDistance = raceDistance;
        this.trackCondition = trackCondition;
        this.trackTemperature = trackTemperature;
        this.raceDataList = raceDataList;
    }

    public int getRaceDistance() {
        return raceDistance;
    }

    public String getTrackCondition() {
        return trackCondition;
    }

    public String getTrackTemperature() {
        return trackTemperature;
    }

    public String getWeather() {
        return weather;
    }

    public void setWeather(String weather) {
        this.weather = weather;
    }

    public String getAirTemperature() {
        return airTemperature;
    }

    public void setAirTemperature(String airTemperature) {
        this.airTemperature = airTemperature;
    }

    public String getHumidity() {
        return humidity;
    }

    public void setHumidity(String humidity) {
        this.humidity = humidity;
    }

    public List<RaceData> getRaceDataList() {
        return raceDataList;
    }
}
