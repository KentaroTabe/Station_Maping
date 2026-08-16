# Station_Maping

日本の鉄道駅の位置と、国勢調査の 3 次メッシュ人口を重ねて可視化するツール群です。

- **Java (Swing)**: 指定した緯度経度範囲の人口密度を青の濃淡で塗り、その上に駅をプロットしたマップをウィンドウ表示します。
- **Python (matplotlib)**: メッシュの人口規模ごとの「総人口」「メッシュ数」の分布グラフを出力します。

## ディレクトリ構成

```
.
├── DL/                     # e-Stat からダウンロードしたメッシュ統計の原本（.zip と展開済み .txt）
│   └── urls.txt            # ダウンロード元 URL の控え（20 件分。全ファイル分ではありません）
└── program/
    ├── Makefile            # コンパイルと地方別マップ表示のターゲット
    ├── StationMapViewer.java   # エントリポイント（JFrame の生成）
    ├── StationMapPanel.java    # 描画本体（人口メッシュの塗り＋駅のプロット）
    ├── MeshDataReader.java     # 人口メッシュ CSV/TXT の読み込み
    ├── MeshUtils.java          # 3 次メッシュコード → 緯度経度矩形の変換
    ├── PopulationMesh.java     # メッシュコードと人口の保持
    ├── Station.java            # 路線名・駅名・緯度経度の保持
    ├── station.txt             # 駅データ（10,373 行）
    ├── population_data/        # Java / Python が読むメッシュデータ（DL/ の複製）
    ├── pop_plot.py             # 人口規模別の分布グラフ生成
    └── pop_graph/              # pop_plot.py の出力 PNG
```

## データ

### 駅データ (`program/station.txt`)

スペース区切りの 4 列。5 列目以降がある行も、先頭 4 列だけを使います。

```
路線名 駅名 緯度 経度
いわて銀河鉄道線 二戸 40.26092 141.28659
```

### 人口メッシュデータ (`program/population_data/`)

e-Stat の「地域メッシュ統計」3 次メッシュ（T001140）の CSV です。文字コードは Shift_JIS (MS932)、1 行目が英字ヘッダー、2 行目が日本語ヘッダーになっています。

| 列 | 用途 |
| --- | --- |
| `KEY_CODE`（無ければ `MESH_ID`） | メッシュコード。8 桁の行のみ採用（3 次メッシュ） |
| `T001140001` | 人口総数。`-` や空文字の行はスキップ |

取得元 URL の形式は次の通りです（`code` が 1 次メッシュ番号）。

```
https://www.e-stat.go.jp/gis/statmap-search/data?statsId=T001140&code=3622&downloadType=2
```

## 使い方（Java マップ）

`station.txt` と `population_data/` を相対パスで参照するため、**`program/` ディレクトリ内で実行**してください。

コンパイル:

```bash
make -C program
```

地方を指定して表示（Makefile に緯度経度範囲が定義済み）:

```bash
make -C program kanto
```

指定できるターゲット: `hokkaido` / `tohoku` / `kanto` / `chubu` / `kansai` / `chugoku` / `shikoku` / `kyushu` / `okinawa`

任意の範囲を指定して直接実行する場合:

```bash
java StationMapViewer <最小緯度> <最大緯度> <最小経度> <最大経度>
```

クラスファイルの削除:

```bash
make -C program clean
```

### 描画の仕様

- 高緯度ほど経度幅が狭くなる分を、範囲中心緯度の `cos` で補正しています。縦横の縮尺は小さい方に揃え、地図はパネル中央に配置されます。正距円筒図法にしたい場合は `StationMapPanel.java` の `cosLat` を `1.0` にしてください。
- メッシュの色は青 (30, 144, 255) 固定で、アルファ値を人口の対数比（読み込んだ全メッシュ中の最大人口を 1.0 とする）で 30〜220 に変化させています。
- 駅は半透明の黒で 2×2 ピクセルの点として描画します。

## 使い方（Python グラフ）

依存パッケージ:

```bash
pip install pandas matplotlib japanize-matplotlib
```

実行（`program/` 直下で `population_data/*.txt` を読み、`pop_graph/` に出力）:

```bash
python program/pop_plot.py
```

ビン幅 50 / 100 / 200 / 500 人ごとに、以下の 2 種類を出力します。

- `mesh_population_sum_<幅>.png` — その人口規模帯に属するメッシュの総人口
- `mesh_count_log_<幅>.png` — その人口規模帯のメッシュ数（対数スケール）

## 注意点

- `program/population_data/` は `DL/` の複製です（`DL/urls.txt` を除いて内容は同一）。データを追加する場合は両方の整合に注意してください。
- `pop_plot.py` は CSV を `encoding='utf-8'` で読みますが、e-Stat の原本は Shift_JIS です。Java 側 (`MeshDataReader.java`) は MS932 を指定しており、両者で扱いが異なります。
- `.class` ファイルがリポジトリに含まれています。ソースを変更した際は `make -C program` で再生成してください。

## 動作環境

- Java: OpenJDK 20 で動作確認
- Python: pandas / matplotlib / japanize-matplotlib
