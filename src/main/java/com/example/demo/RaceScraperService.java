package com.example.demo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RaceScraperService {

    private static final Logger logger = LoggerFactory.getLogger(RaceScraperService.class);

    private static final int TIMEOUT_MS = 10000;
    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36";

    // --- レース全体の情報 ---
    private static final Pattern TRACK_CONDITION_PATTERN = Pattern.compile("走路状況[：:]\\s*([^\\s]+走路)");
    private static final Pattern TRACK_TEMPERATURE_PATTERN = Pattern.compile("走路温度[：:]\\s*(\\d+\\.?\\d*℃)");
    private static final Pattern RACE_DISTANCE_PATTERN = Pattern.compile("(\\d+)m\\(\\d+周\\)");
    private static final Pattern WEATHER_PATTERN = Pattern.compile("天候[：:]\\s*(\\S+)");
    private static final Pattern AIR_TEMP_PATTERN = Pattern.compile("気温[：:]\\s*(\\d+\\.?\\d*℃)");
    private static final Pattern HUMIDITY_PATTERN = Pattern.compile("湿度[：:]\\s*(\\d+\\.?\\d*[%％])");

    // --- 選手のハンデ・試走・偏差 "0m 3.29 0.082" ---
    private static final Pattern PLAYER_DATA_PATTERN = Pattern.compile("(\\d+)m\\s+(\\d+\\.\\d+)\\s+(\\d+\\.\\d+)");

    // --- 近10走・近90日成績 ---
    private static final Pattern RESULT_PATTERN = Pattern.compile("着順：(\\d+-\\d+-\\d+-\\d+)");
    private static final Pattern AVG_ST_PATTERN = Pattern.compile("(\\d+\\.\\d{2})(?=\\s|$)");
    private static final Pattern NIREN_PATTERN = Pattern.compile("2連[：:]\\s*(\\d+\\.\\d+)%");
    private static final Pattern SANREN_PATTERN = Pattern.compile("3連[：:]\\s*(\\d+\\.\\d+)%");

    // --- 前5走 ---
    private static final Pattern DATE_PATTERN = Pattern.compile("(\\d{1,2}/\\d{1,2})");
    private static final Pattern VENUE_PATTERN = Pattern.compile("([\\u4e00-\\u9fa5]+)(\\d+R)");
    private static final Pattern PAST_HANDICAP_PATTERN = Pattern.compile("(\\d+)m");
    private static final Pattern RANK_PATTERN = Pattern.compile("(\\d+)着");
    private static final Pattern PAST_RACE_TIME_PATTERN = Pattern.compile("(\\d+\\.\\d{3})");
    private static final Pattern PAST_TRIAL_PATTERN = Pattern.compile("試(\\d+\\.\\d{2})");
    private static final Pattern PAST_ST_PATTERN = Pattern.compile("ST(\\d+\\.\\d{2})");

    /**
     * 指定されたURLからレース情報をスクレイピングする
     */
    public RaceInfo scrape(String url) throws IOException {
        Document doc = Jsoup.connect(url)
                .timeout(TIMEOUT_MS)
                .userAgent(USER_AGENT)
                .get();
        return parse(doc);
    }

    /**
     * 取得済みのHTMLドキュメントからレース情報を抽出する。
     * HTTP取得（{@link #scrape(String)}）と解析を分離するためのシーム。
     * これにより解析処理を実通信なしで単体テストできる。
     */
    RaceInfo parse(Document doc) {
        int raceDistance = extractRaceDistance(doc);
        String trackCondition = extractTrackCondition(doc);
        String trackTemperature = extractTrackTemperature(doc);
        List<RaceData> raceDataList = extractRaceData(doc, raceDistance);
        extractWinRates(doc, raceDataList);

        RaceInfo info = new RaceInfo(raceDistance, trackCondition, trackTemperature, raceDataList);
        info.setWeather(firstGroup(WEATHER_PATTERN, doc.text()));
        info.setAirTemperature(firstGroup(AIR_TEMP_PATTERN, doc.text()));
        info.setHumidity(firstGroup(HUMIDITY_PATTERN, doc.text()));
        return info;
    }

    /**
     * #ownerBikeData テーブルから良/湿コース別の連対率を抽出し、車番が一致する選手に付与する。
     */
    private void extractWinRates(Document doc, List<RaceData> raceDataList) {
        Element bikeTable = doc.selectFirst("#ownerBikeData table.tb71");
        if (bikeTable == null) {
            return;
        }

        for (Element row : bikeTable.select("tr")) {
            Elements cols = row.select("td");
            if (cols.size() < 9) {
                continue;
            }

            String carNo = cols.get(0).text().trim();
            for (RaceData rd : raceDataList) {
                if (String.valueOf(rd.getNumber()).equals(carNo)) {
                    rd.setGoodWinRate2(cols.get(5).text().trim());
                    rd.setGoodWinRate3(cols.get(6).text().trim());
                    rd.setWetWinRate2(cols.get(7).text().trim());
                    rd.setWetWinRate3(cols.get(8).text().trim());
                    break;
                }
            }
        }
    }

    /**
     * ページから走路状況を抽出する
     */
    private String extractTrackCondition(Document doc) {
        Matcher matcher = TRACK_CONDITION_PATTERN.matcher(doc.text());
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "不明";
    }

    /**
     * ページから走路温度を抽出する
     */
    private String extractTrackTemperature(Document doc) {
        Matcher matcher = TRACK_TEMPERATURE_PATTERN.matcher(doc.text());
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "不明";
    }

    /**
     * ページから競争距離を抽出する。
     * "3100m(6周)" または "4100m(8周)" のような形式を探す。
     */
    private int extractRaceDistance(Document doc) {
        // h3タグから検索
        for (Element h3 : doc.select("h3")) {
            Matcher matcher = RACE_DISTANCE_PATTERN.matcher(h3.text());
            if (matcher.find()) {
                return Integer.parseInt(matcher.group(1));
            }
        }

        // ページ全体のテキストから検索
        Matcher matcher = RACE_DISTANCE_PATTERN.matcher(doc.text());
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }

        logger.warn("競争距離が見つかりませんでした。デフォルト値3100mを使用します。");
        return 3100;
    }

    /**
     * ページから選手データを抽出する
     */
    private List<RaceData> extractRaceData(Document doc, int raceDistance) {
        List<RaceData> raceDataList = new ArrayList<>();

        // class="tb71"のテーブルを探す
        Element mainTable = doc.selectFirst("table.tb71");
        if (mainTable == null) {
            logger.warn("メインテーブルが見つかりません");
            return raceDataList;
        }

        for (Element row : mainTable.select("tr")) {
            try {
                RaceData data = parsePlayerRow(row, raceDistance);
                if (data != null) {
                    raceDataList.add(data);
                }
            } catch (Exception e) {
                logger.debug("行のパースをスキップ: {}", e.getMessage());
            }
        }

        return raceDataList;
    }

    /**
     * 選手行をパースする
     */
    private RaceData parsePlayerRow(Element row, int raceDistance) {
        Elements cells = row.select("td");
        if (cells.size() < 5) {
            return null;
        }

        // 車番を取得（bg-1, bg-2, ... bg-8 のクラスを持つセル）
        Element numberCell = row.selectFirst("td[class*=bg-]");
        if (numberCell == null) {
            return null;
        }

        String numberText = numberCell.text().trim();
        if (!numberText.matches("\\d")) {
            return null;
        }

        int number = Integer.parseInt(numberText);
        if (number < 1 || number > 8) {
            return null;
        }

        // 選手名を取得
        Element nameLink = row.selectFirst("td.racer a[href*=PlayerDetail] strong");
        if (nameLink == null) {
            nameLink = row.selectFirst("a[href*=PlayerDetail] strong");
        }
        if (nameLink == null) {
            return null;
        }
        String name = nameLink.text().trim();

        // 所属を取得（al-center かつ lh_1-6 ではなく、改行<br>を含むセル）
        String affiliation = "";
        for (Element cell : row.select("td.al-center")) {
            if (!cell.hasClass("lh_1-6") && !cell.select("br").isEmpty()) {
                affiliation = cell.text().replace(" ", "").replace("\n", "").trim();
                break;
            }
        }

        // ハンデ・試走タイム・偏差を取得（"0m 3.29 0.082" 形式のセルから）
        int handicap = 0;
        double trialTime = 0;
        double variation = 0;

        for (Element cell : row.select("td.showElm")) {
            String cellText = cell.text().trim().replaceAll("\\s+", " ");
            Matcher dataMatcher = PLAYER_DATA_PATTERN.matcher(cellText);
            if (dataMatcher.find()) {
                handicap = Integer.parseInt(dataMatcher.group(1));
                trialTime = Double.parseDouble(dataMatcher.group(2));
                variation = Double.parseDouble(dataMatcher.group(3));
                break;
            }
        }

        if (trialTime == 0) {
            return null;
        }

        double souteiTime = RaceTimeCalculator.souteiTime(trialTime, variation);
        double raceTime = RaceTimeCalculator.raceTime(raceDistance, handicap, souteiTime);

        RaceData raceData = new RaceData(number, name, handicap, trialTime, variation, souteiTime, raceTime);
        raceData.setAffiliation(affiliation);

        // 前5走を抽出
        raceData.setPastRaces(extractPastRacesFromRow(row));

        // 近10走・近90日成績を抽出
        extractRecentStats(row, raceData);

        return raceData;
    }

    /**
     * 近10走・近90日成績を抽出する。
     * 同一セル内に「近10走 → 近90日」の順で並んでいる前提で、各成績を1件ずつ読み取る。
     */
    private void extractRecentStats(Element row, RaceData raceData) {
        for (Element cell : row.select("td.showElm")) {
            String cellText = cell.text().trim();

            // "着順：X-X-X-X" と "2連" を含むセルを探す
            if (!(cellText.contains("着順：") && cellText.contains("2連"))) {
                continue;
            }

            Matcher resultMatcher = RESULT_PATTERN.matcher(cellText);
            Matcher stMatcher = AVG_ST_PATTERN.matcher(cellText);
            Matcher nirenMatcher = NIREN_PATTERN.matcher(cellText);
            Matcher sanrenMatcher = SANREN_PATTERN.matcher(cellText);

            // 近10走（最初のマッチ）
            RecentStats near10 = nextRecentStats(resultMatcher, stMatcher, nirenMatcher, sanrenMatcher);
            if (near10 != null) {
                raceData.setNear10Stats(near10);

                // 近90日（2番目のマッチ）
                RecentStats near90 = nextRecentStats(resultMatcher, stMatcher, nirenMatcher, sanrenMatcher);
                if (near90 != null) {
                    raceData.setNear90Stats(near90);
                }
            }
            break;
        }
    }

    /**
     * 共有マッチャから「次の1件」分の近走成績を読み取る。
     * 着順が見つからなければ（=これ以上データが無ければ）null を返す。
     */
    private RecentStats nextRecentStats(Matcher resultMatcher, Matcher stMatcher,
                                        Matcher nirenMatcher, Matcher sanrenMatcher) {
        if (!resultMatcher.find()) {
            return null;
        }

        RecentStats stats = new RecentStats();
        stats.setResultPattern(resultMatcher.group(1));
        if (stMatcher.find()) {
            stats.setAvgST(Double.parseDouble(stMatcher.group(1)));
        }
        if (nirenMatcher.find()) {
            stats.setNirenRate(Double.parseDouble(nirenMatcher.group(1)));
        }
        if (sanrenMatcher.find()) {
            stats.setSanrenRate(Double.parseDouble(sanrenMatcher.group(1)));
        }
        return stats;
    }

    /**
     * 行から前5走データを抽出する（日付パターンを含むセルが対象）
     */
    private List<PastRace> extractPastRacesFromRow(Element row) {
        List<PastRace> pastRaces = new ArrayList<>();

        for (Element cell : row.select("td.showElm")) {
            String cellText = cell.text();

            // 日付が含まれているセルのみ対象
            if (!DATE_PATTERN.matcher(cellText).find()) {
                continue;
            }

            try {
                PastRace pastRace = parsePastRaceCell(cellText);
                if (pastRace != null) {
                    pastRaces.add(pastRace);
                }
            } catch (Exception e) {
                logger.debug("前5走パースエラー: {}", e.getMessage());
            }
        }

        return pastRaces;
    }

    /**
     * 前5走のセルテキストをパースする
     */
    private PastRace parsePastRaceCell(String cellText) {
        // 日付を取得 "12/27"
        Matcher dateMatcher = DATE_PATTERN.matcher(cellText);
        if (!dateMatcher.find()) {
            return null;
        }
        String date = dateMatcher.group(1);

        // 場とレース番号を取得 "川口11R"
        String venue = "";
        String raceNo = "";
        Matcher venueMatcher = VENUE_PATTERN.matcher(cellText);
        if (venueMatcher.find()) {
            venue = venueMatcher.group(1);
            raceNo = venueMatcher.group(2);
        }

        // 走路状況を取得
        String condition = extractPastCondition(cellText);

        // ハンデを取得
        int handicap = firstInt(PAST_HANDICAP_PATTERN, cellText);

        // 着順を取得
        int rank = firstInt(RANK_PATTERN, cellText);

        // 走破タイム（3.xxx形式で小数点以下3桁）・試走タイム・STを取得
        double raceTime = firstDouble(PAST_RACE_TIME_PATTERN, cellText);
        double trialTime = firstDouble(PAST_TRIAL_PATTERN, cellText);
        double startTime = firstDouble(PAST_ST_PATTERN, cellText);

        if (rank == 0) {
            return null;
        }

        return new PastRace(date, venue, raceNo, condition, handicap, rank, raceTime, trialTime, startTime);
    }

    /**
     * 前5走セルから走路状況（良/湿/雨/重）を取得する
     */
    private String extractPastCondition(String cellText) {
        if (cellText.contains("良")) {
            return "良";
        } else if (cellText.contains("湿")) {
            return "湿";
        } else if (cellText.contains("雨")) {
            return "雨";
        } else if (cellText.contains("重")) {
            return "重";
        }
        return "";
    }

    /**
     * パターンの最初のキャプチャグループを int として取得する（見つからなければ 0）
     */
    private int firstInt(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
    }

    /**
     * パターンの最初のキャプチャグループを double として取得する（見つからなければ 0）
     */
    private double firstDouble(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? Double.parseDouble(matcher.group(1)) : 0;
    }

    /**
     * パターンの最初のキャプチャグループを文字列として取得する（見つからなければ空文字）
     */
    private String firstGroup(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? matcher.group(1) : "";
    }
}
