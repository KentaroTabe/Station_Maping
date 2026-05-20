// // StationMapPanel.java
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

        // // 1. 描画可能領域のサイズを計算
        // int drawableWidth = getWidth() - 2 * MARGIN;
        // int drawableHeight = getHeight() - 2 * MARGIN;
        // if (drawableWidth <= 0 || drawableHeight <= 0) return;

        // // 2. 緯度経度の範囲を計算
        // double lonRange = maxLon - minLon;
        // double latRange = maxLat - minLat;
        // if (lonRange <= 0 || latRange <= 0) return;
        
        // // 3. 縦横それぞれの縮尺を計算し、より小さい方を統一スケールとして採用
        // double scaleX = drawableWidth / lonRange;
        // double scaleY = drawableHeight / latRange;
        // double scale = Math.min(scaleX, scaleY);

        // // 4. 統一スケールで描画した際の地図のピクセルサイズを計算
        // double mapPixelWidth = lonRange * scale;
        // double mapPixelHeight = latRange * scale;

        // // 5. 地図を描画領域の中央に配置するためのオフセット（余白）を計算
        // double offsetX = MARGIN + (drawableWidth - mapPixelWidth) / 2.0;
        // double offsetY = MARGIN + (drawableHeight - mapPixelHeight) / 2.0;


        drawPopulationBackground(g2d);
        drawStations(g2d);
    }

    private void drawPopulationBackground(Graphics2D g2d) {
        if (populationData == null || populationData.isEmpty()) return;

        int panelWidth = getWidth();
        int panelHeight = getHeight();
        double lonRange = maxLon - minLon;
        double latRange = maxLat - minLat;
        double scaleX = (panelWidth - 2 * MARGIN) / lonRange;
        double scaleY = (panelHeight - 2 * MARGIN) / latRange;

        for (PopulationMesh mesh : populationData) {
            try {
                Rectangle2D.Double bounds = MeshUtils.getLatLonBounds(mesh.getMeshCode());
                
                if (bounds.getMaxX() > minLon && bounds.getX() < maxLon &&
                    bounds.getMaxY() > minLat && bounds.getY() < maxLat) {

                    int x = MARGIN + (int) ((bounds.getX() - minLon) * scaleX);
                    int y = panelHeight - MARGIN - (int) ((bounds.getY() + bounds.getHeight() - minLat) * scaleY);
                    int w = (int) Math.ceil(bounds.getWidth() * scaleX);
                    int h = (int) Math.ceil(bounds.getHeight() * scaleY);
                    
                    g2d.setColor(getColorForPopulation(mesh.getPopulation()));
                    g2d.fillRect(x, y, w, h);
                }
            } catch (IllegalArgumentException e) {
                // 不正なメッシュコードは無視
            }
        }
    }
    
    private void drawStations(Graphics2D g2d) {
        if (allStations.isEmpty()) return;
        
        int panelWidth = getWidth();
        int panelHeight = getHeight();
        double lonRange = maxLon - minLon;
        double latRange = maxLat - minLat;
        double scaleX = (panelWidth - 2 * MARGIN) / lonRange;
        double scaleY = (panelHeight - 2 * MARGIN) / latRange;

        // g2d.setColor(new Color(255, 255, 255, 200)); // 半透明の白
        g2d.setColor(new Color(0, 0, 0, 200));

        for (Station station : allStations) {
             if (station.getLatitude() >= minLat && station.getLatitude() <= maxLat &&
                station.getLongitude() >= minLon && station.getLongitude() <= maxLon) {
                int x = MARGIN + (int) ((station.getLongitude() - minLon) * scaleX);
                int y = panelHeight - MARGIN - (int) ((station.getLatitude() - minLat) * scaleY);
                g2d.fillOval(x-1, y-1, 2, 2);
            }
        }
    }

    /**
     * 人口の値に基づいて、青色の濃淡を決定するメソッド。
     * @param population 人口数
     * @return 対応する色（不透明度で濃淡を表現）
     */
    private Color getColorForPopulation(int population) {
        // 人口が0以下のメッシュは描画しない（完全に透明）
        if (population <= 0) {
            return new Color(0, 0, 0, 0);
        }
        
        // データセットの最大人口が0または1の場合は、最低色の薄い青を返す
        if (this.maxPopulation <= 1) {
            return new Color(30, 144, 255, 50); // 薄い青色
        }

        // 対数スケールで0.0から1.0の比率を計算
        double ratio = Math.log(population) / Math.log(this.maxPopulation);
        ratio = Math.max(0.0, Math.min(1.0, ratio)); // 念のため比率を0.0-1.0の範囲に収める

        // 色は青系統の色で固定
        int red = 30;
        int green = 144;
        int blue = 255;
        
        // 不透明度（アルファ値）を人口比率に応じて変化させる (最低30から最大220まで)
        // これにより「青の濃淡」が表現される
        int alpha = 30 + (int)(190 * ratio);

        return new Color(red, green, blue, alpha);
    }
}
