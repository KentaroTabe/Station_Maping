import os
import glob
import pandas as pd
import matplotlib.pyplot as plt
import japanize_matplotlib

def main():
    # 1. 出力先ディレクトリの作成
    # 存在しない場合は自動で作成されます
    out_dir = 'pop_graph'
    os.makedirs(out_dir, exist_ok=True)

    # 2. データの読み込み
    file_paths = glob.glob('population_data/*.txt')
    df_list = []

    for path in file_paths:
        # e-Statメッシュ統計の形式を想定し、2行目を読み飛ばす
        df = pd.read_csv(path, skiprows=[1], encoding='utf-8')
        df_list.append(df)

    if not df_list:
        raise FileNotFoundError("population_data/ ディレクトリにテキストファイルが見つかりません。")

    all_data = pd.concat(df_list, ignore_index=True)

    # 3. データの前処理
    target_col = 'T001140001'
    all_data['population'] = pd.to_numeric(all_data[target_col], errors='coerce')
    valid_data = all_data.dropna(subset=['population']).copy()

    # 4. 人口幅のリストに基づくループ処理
    bin_widths = [50, 100, 200, 500]
    max_pop = valid_data['population'].max()

    for bin_width in bin_widths:
        # ビンの範囲を設定
        bins = range(0, int(max_pop) + bin_width * 2, bin_width)
        valid_data['pop_range'] = pd.cut(valid_data['population'], bins=bins, right=False)

        # --- グラフ1: 人口規模ごとの「総人口」 ---
        grouped_sum = valid_data.groupby('pop_range', observed=True)['population'].sum()
        x_centers_sum = [b.mid for b in grouped_sum.index]

        plt.figure(figsize=(10, 6))
        plt.bar(x_centers_sum, grouped_sum.values, width=bin_width * 0.8, color='skyblue', edgecolor='black')
        plt.title(f'メッシュの人口規模と総人口の関係（幅: {bin_width}）')
        plt.xlabel(f'メッシュの人口 (人) ※{bin_width}人ごとの範囲')
        plt.ylabel('その範囲のメッシュの総人口 (人)')
        plt.grid(axis='y', linestyle='--', alpha=0.7)
        
        plt.tight_layout()
        # pop_graphディレクトリに保存
        plt.savefig(os.path.join(out_dir, f'mesh_population_sum_{bin_width}.png'))
        plt.close()  # メモリ解放

        # --- グラフ2: 人口規模ごとの「メッシュ数」（対数スケール） ---
        grouped_count = valid_data.groupby('pop_range', observed=True).size()
        x_centers_count = [b.mid for b in grouped_count.index]

        plt.figure(figsize=(10, 6))
        plt.bar(x_centers_count, grouped_count.values, width=bin_width * 0.8, color='lightcoral', edgecolor='black', log=True)
        plt.title(f'メッシュの人口規模とメッシュ数の関係（幅: {bin_width}、対数スケール）')
        plt.xlabel(f'メッシュの人口 (人) ※{bin_width}人ごとの範囲')
        plt.ylabel('メッシュ数 (個) ※対数スケール')
        plt.grid(axis='y', linestyle='--', alpha=0.7)
        
        plt.tight_layout()
        # pop_graphディレクトリに保存
        plt.savefig(os.path.join(out_dir, f'mesh_count_log_{bin_width}.png'))
        plt.close()  # メモリ解放

if __name__ == "__main__":
    main()