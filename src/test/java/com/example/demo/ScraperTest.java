package com.example.demo;

import java.util.List;

public class ScraperTest {
    public static void main(String[] args) throws Exception {
        String url = "https://www.oddspark.com/autorace/RaceList.do?raceDy=20251228&placeCd=02&raceNo=12";

        RaceScraperService service = new RaceScraperService();
        RaceInfo info = service.scrape(url);

        System.out.println("=== Race Distance ===");
        System.out.println(info.getRaceDistance() + "m");

        System.out.println("\n=== Race Data ===");
        List<RaceData> dataList = info.getRaceDataList();
        System.out.println("Player count: " + dataList.size());

        for (RaceData data : dataList) {
            System.out.println("\n--- " + data.getNumber() + " " + data.getName() + " ---");
            System.out.println("Handicap: " + data.getHandicap() + "m");
            System.out.println("Trial Time: " + data.getTrialTime());
            System.out.println("Variation: " + data.getVariation());

            System.out.println("Near 10: " + data.getNear10Stats().getResultPattern() +
                    " 2ren:" + data.getNear10Stats().getNirenRate() + "%" +
                    " 3ren:" + data.getNear10Stats().getSanrenRate() + "%");
            System.out.println("Near 90: " + data.getNear90Stats().getResultPattern() +
                    " 2ren:" + data.getNear90Stats().getNirenRate() + "%" +
                    " 3ren:" + data.getNear90Stats().getSanrenRate() + "%");

            System.out.println("Past Races: " + data.getPastRaces().size());
        }
    }
}
