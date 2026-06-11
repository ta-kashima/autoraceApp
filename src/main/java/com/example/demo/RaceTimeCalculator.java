package com.example.demo;

/**
 * オートレースの想定タイム計算ロジック。
 *
 * <p>解析処理（{@link RaceScraperService}）から計算を切り離した純粋関数群。
 * 単体テストが容易で、将来の補正（走路状況・気温など）はここに集約できる。
 */
public final class RaceTimeCalculator {

    /** 想定レースタイムの距離換算単位（100mあたりのタイムに換算する） */
    private static final double DISTANCE_UNIT = 100.0;

    private RaceTimeCalculator() {
    }

    /**
     * 想定タイム = 試走タイム + 偏差
     */
    public static double souteiTime(double trialTime, double variation) {
        return trialTime + variation;
    }

    /**
     * 実走距離 = 競争距離 + ハンデ(m)
     */
    public static int actualDistance(int raceDistance, int handicap) {
        return raceDistance + handicap;
    }

    /**
     * 想定レースタイム = 実走距離 × 想定タイム ÷ 100
     */
    public static double raceTime(int raceDistance, int handicap, double souteiTime) {
        return actualDistance(raceDistance, handicap) * souteiTime / DISTANCE_UNIT;
    }
}
