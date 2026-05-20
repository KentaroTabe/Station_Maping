// StationMapPanel.java
import javax.swing.*;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class StationMapPanel extends JPanel {

    private final List<Station> allStations = new ArrayList<>();
    private final List<PopulationMesh> populationData;
    private final double minLat, maxLat, minLon, maxLon;
    private static final int MARGIN = 30;
    private int maxPopulation = 0;

    public StationMapPanel(String stationFilePath, String populationDataDir, double minLat, double maxLat, double minLon, double maxLon) {
        this.minLat = minLat;
        this.maxLat = maxLat;
        this.minLon = minLon;
        this.maxLon = maxLon;

        loadStations(stationFilePath);
        this.populationData = MeshDataReader.readFromDirectory(populationDataDir);

        for (PopulationMesh mesh : this.populationData) {
            if (mesh.getPopulation() > maxPopulation) {
                maxPopulation = mesh.getPopulation();
            }
        }
        System.out.println("読み込まれたメッシュデータの最大人口: " + maxPopulation);
    }
    
    private void loadStations(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length >= 4) {
                    try {
                        String lineName = parts[0];
                        String stationName = parts[1];
                        double lat = Double.parseDouble(parts[2]);
                        double lon = Double.parseDouble(parts[3]);
                        allStations.add(new Station(lineName, stationName, lat, lon));
                    } catch (NumberFormatException e) {
                        // Ignore
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. 描画可能領域のサイズを計算
        int drawableWidth = getWidth() - 2 * MARGIN;
        int drawableHeight = getHeight() - 2 * MARGIN;
        if (drawableWidth <= 0 || drawableHeight <= 0) return;

        // 2. 緯度経度の範囲を計算
        double lonRange = maxLon - minLon;
        double latRange = maxLat - minLat;
        if (lonRange <= 0 || latRange <= 0) return;
        
        // 【重要】高緯度ほど経度幅が狭くなる特性を補正するため、中心緯度におけるCos値を計算
        // (単純な緯度経度の数値の比率（正距円筒図法）で合わせたい場合は cosLat = 1.0 にしてください)
        double midLat = (minLat + maxLat) / 2.0;
        double cosLat = Math.cos(Math.toRadians(midLat));

        // 3. 縦横それぞれの縮尺を計算し、より小さい方を「統一スケール」として採用
        double scaleX = drawableWidth / (lonRange * cosLat);
        double scaleY = drawableHeight / latRange;
        double scale = Math.min(scaleX, scaleY);

        // 4. 統一スケールで描画した際の地図の実際のピクセルサイズを計算
        double mapPixelWidth = lonRange * cosLat * scale;
        double mapPixelHeight = latRange * scale;

        // 5. 地図を描画領域の中央に配置するためのオフセット（余白）を計算
        double offsetX = MARGIN + (drawableWidth - mapPixelWidth) / 2.0;
        double offsetY = MARGIN + (drawableHeight - mapPixelHeight) / 2.0;

        // 描画メソッドに計算したスケールとオフセットを渡す
        drawPopulationBackground(g2d, scale, cosLat, offsetX, offsetY);
        drawStations(g2d, scale, cosLat, offsetX, offsetY);
    }

    private void drawPopulationBackground(Graphics2D g2d, double scale, double cosLat, double offsetX, double offsetY) {
        if (populationData == null || populationData.isEmpty()) return;

        int panelHeight = getHeight();

        for (PopulationMesh mesh : populationData) {
            try {
                Rectangle2D.Double bounds = MeshUtils.getLatLonBounds(mesh.getMeshCode());
                
                if (bounds.getMaxX() > minLon && bounds.getX() < maxLon &&
                    bounds.getMaxY() > minLat && bounds.getY() < maxLat) {

                    // 経度方向の座標変換には scale * cosLat を適用
                    int x = (int) (offsetX + (bounds.getX() - minLon) * scale * cosLat);
                    
                    // Javaの座標（上が0）に対応するため、画面下端(panelHeight - offsetY)から緯度方向のピクセル数を引く
                    int y = panelHeight - (int) offsetY - (int) ((bounds.getY() + bounds.getHeight() - minLat) * scale);
                    
                    // メッシュの幅と高さも統一スケールに基づいて計算
                    int w = (int) Math.ceil(bounds.getWidth() * scale * cosLat);
                    int h = (int) Math.ceil(bounds.getHeight() * scale);
                    
                    g2d.setColor(getColorForPopulation(mesh.getPopulation()));
                    g2d.fillRect(x, y, w, h);
                }
            } catch (IllegalArgumentException e) {
                // 不正なメッシュコードは無視
            }
        }
    }
    
    private void drawStations(Graphics2D g2d, double scale, double cosLat, double offsetX, double offsetY) {
        if (allStations.isEmpty()) return;
        
        int panelHeight = getHeight();
        g2d.setColor(new Color(0, 0, 0, 200)); // 半透明の黒

        for (Station station : allStations) {
             if (station.getLatitude() >= minLat && station.getLatitude() <= maxLat &&
                station.getLongitude() >= minLon && station.getLongitude() <= maxLon) {
                 
                // 背景と同じロジックで駅をプロット
                int x = (int) (offsetX + (station.getLongitude() - minLon) * scale * cosLat);
                int y = panelHeight - (int) offsetY - (int) ((station.getLatitude() - minLat) * scale);
                
                g2d.fillOval(x - 1, y - 1, 2, 2);
            }
        }
    }

    /**
     * 人口の値に基づいて、青色の濃淡を決定するメソッド。
     * @param population 人口数
     * @return 対応する色（不透明度で濃淡を表現）
     */
    private Color getColorForPopulation(int population) {
        if (population <= 0) {
            return new Color(0, 0, 0, 0);
        }
        
        if (this.maxPopulation <= 1) {
            return new Color(30, 144, 255, 50);
        }

        double ratio = Math.log(population) / Math.log(this.maxPopulation);
        ratio = Math.max(0.0, Math.min(1.0, ratio));

        int red = 30;
        int green = 144;
        int blue = 255;
        
        int alpha = 30 + (int)(190 * ratio);

        return new Color(red, green, blue, alpha);
    }
}