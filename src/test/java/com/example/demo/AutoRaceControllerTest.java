package com.example.demo;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Controller + Thymeleaf の結合テスト。
 * 統合した新フィールド（所属・気象・良湿連対率）が画面に描画されること、
 * およびURLバリデーションが機能することを検証する。
 */
@SpringBootTest
@AutoConfigureMockMvc
class AutoRaceControllerTest {

    private static final String VALID_URL = "https://www.oddspark.com/autorace/RaceList.do";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RaceScraperService scraperService;

    @Test
    void rendersResultWithMergedFields() throws Exception {
        RaceData p = new RaceData(1, "山田太郎", 0, 3.29, 0.082, 3.372, 104.532);
        p.setAffiliation("山口39期");
        p.setGoodWinRate2("70.0%");
        p.setGoodWinRate3("80.0%");
        p.setWetWinRate2("40.0%");
        p.setWetWinRate3("55.0%");

        RaceInfo info = new RaceInfo(3100, "良走路", "25.5℃", List.of(p));
        info.setWeather("晴");
        info.setAirTemperature("20.0℃");
        info.setHumidity("50％");

        when(scraperService.scrape(VALID_URL)).thenReturn(info);

        mockMvc.perform(post("/").param("raceUrl", VALID_URL))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("山口39期")))
                .andExpect(content().string(containsString("晴")))
                .andExpect(content().string(containsString("20.0℃")))
                .andExpect(content().string(containsString("70.0%")))
                .andExpect(content().string(containsString("55.0%")));
    }

    @Test
    void rejectsNonOddsparkUrl() throws Exception {
        mockMvc.perform(post("/").param("raceUrl", "https://evil.example.com/autorace/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("オートレースURL")));
    }

    @Test
    void rejectsLookalikeDomain() throws Exception {
        // "eviloddspark.com" は endsWith("oddspark.com") を通過してしまうため、厳密判定で弾く
        mockMvc.perform(post("/").param("raceUrl", "https://eviloddspark.com/autorace/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("オートレースURL")));
    }

    @Test
    void acceptsOddsparkSubdomain() throws Exception {
        RaceInfo info = new RaceInfo(3100, "良走路", "25.5℃",
                List.of(new RaceData(1, "山田太郎", 0, 3.29, 0.082, 3.372, 104.532)));
        String url = "https://www.oddspark.com/autorace/OneDayPlayer.do";
        when(scraperService.scrape(url)).thenReturn(info);

        mockMvc.perform(post("/").param("raceUrl", url))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("山田太郎")));
    }
}
