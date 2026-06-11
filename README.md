# autoraceApp — オートレース想定タイム計算アプリ

---

## 主な機能

- 出走表URLからのデータ取得（スクレイピング）
- 想定タイム・想定走破タイムの自動計算
- **想定走破タイム順** / **平均ST順** のランキング表示
- 選手別の詳細表示（近10走 / 近90日成績、コース別連対率、前5走）
- レース環境情報の表示（競争距離・走路状況・走路温度・天候・気温・湿度）
- 車番カラー・連対率・ST上位の色分けによる視認性の高いUI

---

## 技術スタック

| 区分 | 採用技術 |
|---|---|
| 言語 | Java 21 |
| フレームワーク | Spring Boot 3.5.0（Spring MVC） |
| テンプレート | Thymeleaf |
| HTML解析 | jsoup 1.18.1 |
| ビルド | Gradle（Wrapper 同梱） |
| テスト | JUnit 5 / Spring Boot Test / MockMvc / Mockito |

---

## 計算ロジック

```
想定タイム      = 試走タイム + 試走偏差
実走距離        = 競争距離 + ハンデ(m)
想定走破タイム  = 実走距離 × 想定タイム ÷ 100
```

---

## ディレクトリ構成

```
autoraceApp/
├── build.gradle / settings.gradle / gradlew(.bat) / gradle/
└── src/
    ├── main/java/com/example/demo/
    │   ├── AutoRaceApplication.java   起動クラス
    │   ├── AutoRaceController.java    画面遷移・リクエスト処理・ランキング生成
    │   ├── RaceScraperService.java    スクレイピング・HTML解析（中核）
    │   ├── RaceTimeCalculator.java    想定タイム計算（純粋関数）
    │   ├── RaceInfo / RaceData / PastRace / RecentStats   DTO
    │   └── resources/templates/calcForm.html   入力フォーム＋結果表示
    └── test/java/com/example/demo/   各種テスト ＋ resources/sample-race.html
```
---

## 著作権・ライセンス / Copyright & License

このリポジトリに含まれるすべてのコード・資料は著作権により保護されています。
著作権者の明示的な許可なく、以下の行為を一切禁止します：

- 複製
- 改変
- 再配布
- 商用利用
- 他プロジェクトへの組み込み

本リポジトリの内容は「閲覧のみ」を目的として公開されています。
この条件に同意しない場合は、閲覧を中止してください。

---

All content in this repository is protected by copyright.
The following actions are strictly prohibited without explicit permission from the copyright holder:

- Copying
- Modification
- Redistribution
- Commercial use
- Integration into other projects

This repository is made available for viewing purposes only.
If you do not agree to these terms, please refrain from viewing the contents.
