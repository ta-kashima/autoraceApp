package com.example.demo;

/**
 * 近走成績データ（近10走・近90日・近180日）
 */
public class RecentStats {
    private String resultPattern;   // 着別成績 "X-X-X-X"
    private double avgST;           // 平均ST
    private double nirenRate;       // 2連対率
    private double sanrenRate;      // 3連対率

    public RecentStats() {
        this.resultPattern = "";
        this.avgST = 0;
        this.nirenRate = 0;
        this.sanrenRate = 0;
    }

    public RecentStats(String resultPattern, double avgST, double nirenRate, double sanrenRate) {
        this.resultPattern = resultPattern;
        this.avgST = avgST;
        this.nirenRate = nirenRate;
        this.sanrenRate = sanrenRate;
    }

    public String getResultPattern() {
        return resultPattern;
    }

    public void setResultPattern(String resultPattern) {
        this.resultPattern = resultPattern;
    }

    public double getAvgST() {
        return avgST;
    }

    public void setAvgST(double avgST) {
        this.avgST = avgST;
    }

    public double getNirenRate() {
        return nirenRate;
    }

    public void setNirenRate(double nirenRate) {
        this.nirenRate = nirenRate;
    }

    public double getSanrenRate() {
        return sanrenRate;
    }

    public void setSanrenRate(double sanrenRate) {
        this.sanrenRate = sanrenRate;
    }
}
