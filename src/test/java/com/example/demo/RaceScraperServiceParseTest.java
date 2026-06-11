package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.util.List;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;

/**
 * {@link RaceScraperService#parse(Document)} の回帰テスト。
 * ローカルHTML fixture を解析し、結果が変わらないことを保証する安全網。
 */
class RaceScraperServiceParseTest {

    private static final double DELTA = 0.0001;

    private Document loadFixture() throws Exception {
        File html = new File("src/test/resources/sample-race.html");
        return Jsoup.parse(html, "UTF-8");
    }

    @Test
    void parsesRaceLevelInfo() throws Exception {
        RaceInfo info = new RaceScraperService().parse(loadFixture());

        assertEquals(3100, info.getRaceDistance());
        assertEquals("良走路", info.getTrackCondition());
        assertEquals("25.5℃", info.getTrackTemperature());
        assertEquals(2, info.getRaceDataList().size());
    }

    @Test
    void parsesWeatherInfo() throws Exception {
        RaceInfo info = new RaceScraperService().parse(loadFixture());

        assertEquals("晴", info.getWeather());
        assertEquals("20.0℃", info.getAirTemperature());
        assertEquals("50％", info.getHumidity());
    }

    @Test
    void parsesAffiliation() throws Exception {
        RaceInfo info = new RaceScraperService().parse(loadFixture());

        assertEquals("山口39期", info.getRaceDataList().get(0).getAffiliation());
        assertEquals("飯塚33期", info.getRaceDataList().get(1).getAffiliation());
    }

    @Test
    void parsesGoodAndWetWinRates() throws Exception {
        RaceInfo info = new RaceScraperService().parse(loadFixture());

        RaceData p1 = info.getRaceDataList().get(0);
        assertEquals("70.0%", p1.getGoodWinRate2());
        assertEquals("80.0%", p1.getGoodWinRate3());
        assertEquals("40.0%", p1.getWetWinRate2());
        assertEquals("55.0%", p1.getWetWinRate3());

        RaceData p2 = info.getRaceDataList().get(1);
        assertEquals("60.0%", p2.getGoodWinRate2());
        assertEquals("50.0%", p2.getWetWinRate3());
    }

    @Test
    void parsesPlayerBasicAndCalculatedFields() throws Exception {
        RaceInfo info = new RaceScraperService().parse(loadFixture());
        RaceData p1 = info.getRaceDataList().get(0);

        assertEquals(1, p1.getNumber());
        assertEquals("山田太郎", p1.getName());
        assertEquals(0, p1.getHandicap());
        assertEquals(3.29, p1.getTrialTime(), DELTA);
        assertEquals(0.082, p1.getVariation(), DELTA);
        // 想定タイム = 試走 + 偏差
        assertEquals(3.372, p1.getSouteiTime(), DELTA);
        // 想定レースタイム = (距離 + ハンデ) * 想定タイム / 100
        assertEquals((3100 + 0) * 3.372 / 100.0, p1.getRaceTime(), DELTA);

        RaceData p2 = info.getRaceDataList().get(1);
        assertEquals(2, p2.getNumber());
        assertEquals("鈴木次郎", p2.getName());
        assertEquals(10, p2.getHandicap());
        assertEquals(3.31, p2.getTrialTime(), DELTA);
        assertEquals(3.385, p2.getSouteiTime(), DELTA);
        assertEquals((3100 + 10) * 3.385 / 100.0, p2.getRaceTime(), DELTA);
    }

    @Test
    void parsesRecentStats() throws Exception {
        RaceInfo info = new RaceScraperService().parse(loadFixture());
        RaceData p1 = info.getRaceDataList().get(0);

        RecentStats near10 = p1.getNear10Stats();
        assertEquals("8-1-0-1", near10.getResultPattern());
        assertEquals(0.05, near10.getAvgST(), DELTA);
        assertEquals(50.0, near10.getNirenRate(), DELTA);
        assertEquals(60.0, near10.getSanrenRate(), DELTA);

        RecentStats near90 = p1.getNear90Stats();
        assertEquals("20-5-3-2", near90.getResultPattern());
        assertEquals(0.07, near90.getAvgST(), DELTA);
        assertEquals(45.0, near90.getNirenRate(), DELTA);
        assertEquals(55.0, near90.getSanrenRate(), DELTA);
    }

    @Test
    void parsesPastRaces() throws Exception {
        RaceInfo info = new RaceScraperService().parse(loadFixture());
        RaceData p1 = info.getRaceDataList().get(0);

        List<PastRace> past = p1.getPastRaces();
        assertEquals(2, past.size());

        PastRace r1 = past.get(0);
        assertEquals("12/27", r1.getDate());
        assertEquals("川口11R", r1.getVenueRace());
        assertEquals("良", r1.getCondition());
        assertEquals(10, r1.getHandicap());
        assertEquals(3, r1.getRank());
        assertEquals(3.275, r1.getRaceTime(), DELTA);
        assertEquals(3.29, r1.getTrialTime(), DELTA);
        assertEquals(0.03, r1.getStartTime(), DELTA);

        PastRace r2 = past.get(1);
        assertEquals("12/20", r2.getDate());
        assertEquals("浜松9R", r2.getVenueRace());
        assertEquals(1, r2.getRank());
    }
}
