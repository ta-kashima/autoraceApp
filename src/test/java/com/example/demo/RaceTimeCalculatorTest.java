package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RaceTimeCalculatorTest {

    private static final double DELTA = 0.0001;

    @Test
    void souteiTimeIsTrialPlusVariation() {
        assertEquals(3.372, RaceTimeCalculator.souteiTime(3.29, 0.082), DELTA);
    }

    @Test
    void actualDistanceAddsHandicap() {
        assertEquals(3100, RaceTimeCalculator.actualDistance(3100, 0));
        assertEquals(3110, RaceTimeCalculator.actualDistance(3100, 10));
    }

    @Test
    void raceTimeScalesByDistanceOverHundred() {
        // ハンデ0: 3100 * 3.372 / 100
        assertEquals(104.532, RaceTimeCalculator.raceTime(3100, 0, 3.372), DELTA);
        // ハンデ10: 3110 * 3.385 / 100
        assertEquals(105.2735, RaceTimeCalculator.raceTime(3100, 10, 3.385), DELTA);
    }
}
