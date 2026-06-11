package com.example.demo;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AutoRaceController {

    private static final Logger logger = LoggerFactory.getLogger(AutoRaceController.class);

    private final RaceScraperService scraperService;

    public AutoRaceController(RaceScraperService scraperService) {
        this.scraperService = scraperService;
    }

    @GetMapping("/")
    public String showForm() {
        return "calcForm";
    }

    @PostMapping("/")
    public String scrapeRaceData(
            @RequestParam("raceUrl") String raceUrl,
            Model model) {

        if (raceUrl == null || raceUrl.isBlank()) {
            model.addAttribute("error", "URLを入力してください");
            return "calcForm";
        }

        // URLバリデーション（URIでhostを解析し oddspark.com 配下のみ許可）
        if (!isAllowedUrl(raceUrl)) {
            model.addAttribute("error", "オッズパークのオートレースURLを入力してください");
            return "calcForm";
        }

        try {
            logger.info("スクレイピング開始: {}", raceUrl);
            RaceInfo raceInfo = scraperService.scrape(raceUrl);

            List<RaceData> raceDataList = raceInfo.getRaceDataList();
            logger.info("取得データ数: {}", raceDataList.size());

            if (raceDataList.isEmpty()) {
                model.addAttribute("error", "レースデータを取得できませんでした");
                return "calcForm";
            }

            for (RaceData data : raceDataList) {
                logger.info("選手: {} {} ハンデ:{}m 試走:{} 偏差:{} 前5走:{}件",
                    data.getNumber(), data.getName(), data.getHandicap(),
                    data.getTrialTime(), data.getVariation(), data.getPastRaces().size());
            }

            List<RaceData> rankList = new ArrayList<>(raceDataList);
            rankList.sort(Comparator.comparingDouble(RaceData::getRaceTime));

            // 平均STランキング（早い順）
            List<RaceData> stRankList = new ArrayList<>(raceDataList);
            stRankList.sort(Comparator.comparingDouble(d -> d.getNear10Stats().getAvgST()));
            Map<Integer, Integer> stRankMap = new HashMap<>();
            for (int i = 0; i < stRankList.size(); i++) {
                stRankMap.put(stRankList.get(i).getNumber(), i + 1);
            }

            model.addAttribute("raceDistance", raceInfo.getRaceDistance());
            model.addAttribute("trackCondition", raceInfo.getTrackCondition());
            model.addAttribute("trackTemperature", raceInfo.getTrackTemperature());
            model.addAttribute("weather", raceInfo.getWeather());
            model.addAttribute("airTemperature", raceInfo.getAirTemperature());
            model.addAttribute("humidity", raceInfo.getHumidity());
            model.addAttribute("raceDataList", raceDataList);
            model.addAttribute("rankList", rankList);
            model.addAttribute("stRankMap", stRankMap);
            model.addAttribute("raceUrl", raceUrl);
            logger.info("Model設定完了");

        } catch (IOException e) {
            // 詳細はサーバログのみに記録し、画面には内部情報を出さない
            logger.error("スクレイピング失敗: {}", raceUrl, e);
            model.addAttribute("error", "データの取得に失敗しました。URLを確認して再度お試しください。");
        } catch (Exception e) {
            logger.error("予期しないエラー: {}", raceUrl, e);
            model.addAttribute("error", "予期しないエラーが発生しました。時間をおいて再度お試しください。");
        }

        return "calcForm";
    }

    /**
     * URLが許可ドメイン（oddspark.com 本体またはそのサブドメイン）かどうかを判定する。
     * 単純な endsWith では "eviloddspark.com" のような偽装を通すため、
     * ホスト名の完全一致または ".oddspark.com" で終わることを要求する。
     */
    private boolean isAllowedUrl(String raceUrl) {
        try {
            String host = new URI(raceUrl).getHost();
            return host != null
                    && (host.equals("oddspark.com") || host.endsWith(".oddspark.com"));
        } catch (Exception e) {
            return false;
        }
    }
}
