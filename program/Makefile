# コンパイラと実行環境の定義
JCC = javac
JVM = java

# メインクラスの指定
MAIN_CLASS = StationMapViewer

# ソースファイルとクラスファイルの自動検出
SOURCES = $(wildcard *.java)
CLASSES = $(SOURCES:.java=.class)

# --- ターゲットの定義 ---

# デフォルトターゲット: 'make' とだけ打った場合に実行される
all: $(CLASSES)
	@echo "コンパイルが完了しました。"
	@echo "使用可能なターゲット: make help"

# 各クラスファイルのコンパイルルール
%.class: %.java
	$(JCC) $<

# --- 地方ごとの実行ターゲット（緯度経度の範囲を正方形に調整済み） ---

# .PHONY を使い、ファイル名とターゲット名が衝突しないようにする
.PHONY: all clean help hokkaido tohoku kanto chubu kansai chugoku shikoku kyushu okinawa

# 北海道地方
hokkaido: all
	@echo "--- 北海道地方のマップを生成します ---"
	$(JVM) $(MAIN_CLASS) 40.4 46.9 139.5 146.0

# 東北地方
tohoku: all
	@echo "--- 東北地方のマップを生成します ---"
	$(JVM) $(MAIN_CLASS) 36.8 41.6 138.1 142.9

# 関東地方
kanto: all
	@echo "--- 関東地方のマップを生成します ---"
	$(JVM) $(MAIN_CLASS) 34.75 37.25 138.5 141.0

# 中部地方
chubu: all
	@echo "--- 中部地方のマップを生成します ---"
	$(JVM) $(MAIN_CLASS) 34.25 38.25 136.0 140.0

# 関西（近畿）地方
kansai: all
	@echo "--- 関西地方のマップを生成します ---"
	$(JVM) $(MAIN_CLASS) 33.45 35.85 134.15 136.55

# 中国地方
chugoku: all
	@echo "--- 中国地方のマップを生成します ---"
	$(JVM) $(MAIN_CLASS) 33.15 36.65 131.0 134.5

# 四国地方
shikoku: all
	@echo "--- 四国地方のマップを生成します ---"
	$(JVM) $(MAIN_CLASS) 32.5 34.8 132.5 134.8

# 九州地方（沖縄を除く）
kyushu: all
	@echo "--- 九州地方のマップを生成します（沖縄を除く） ---"
	$(JVM) $(MAIN_CLASS) 31.0 34.0 129.25 132.25

# 沖縄地方
okinawa: all
	@echo "--- 沖縄地方のマップを生成します ---"
	$(JVM) $(MAIN_CLASS) 26.0 27.0 127.5 128.5


# --- クリーンアップとヘルプ ---

# コンパイルされた.classファイルを削除
clean:
	@echo "コンパイル済みファイルを削除します..."
	rm -f *.class

# 使い方を表示
help:
	@echo "日本の8地方に対応したマップを生成します。"
	@echo "使用法:"
	@echo "  make          - 全てのJavaソースをコンパイルします。"
	@echo "  make hokkaido   - 北海道地方のマップを表示します。"
	@echo "  make tohoku     - 東北地方のマップを表示します。"
	@echo "  make kanto      - 関東地方のマップを表示します。"
	@echo "  make chubu      - 中部地方のマップを表示します。"
	@echo "  make kansai     - 関西地方のマップを表示します。"
	@echo "  make chugoku    - 中国地方のマップを表示します。"
	@echo "  make shikoku    - 四国地方のマップを表示します。"
	@echo "  make kyushu     - 九州地方（沖縄除く）のマップを表示します。"
	@echo "  make okinawa    - 沖縄地方のマップを表示します。"
	@echo "  make clean      - コンパイルされたclassファイルを削除します。"