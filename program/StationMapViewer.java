// StationMapViewer.java
import javax.swing.*;
import java.awt.*;

public class StationMapViewer {
    public static void main(String[] args) {
        if (args.length < 4) {
            System.out.println("使い方: java StationMapViewer <最小緯度> <最大緯度> <最小経度> <最大経度>");
            System.out.println("例（関東）: java StationMapViewer 35.0 36.5 139.0 141.0");
            return;
        }

        final double minLat = Double.parseDouble(args[0]);
        final double maxLat = Double.parseDouble(args[1]);
        final double minLon = Double.parseDouble(args[2]);
        final double maxLon = Double.parseDouble(args[3]);
        
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("人口密度マップ付き駅プロット");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 800);
            
            // 駅データと人口データフォルダのパスを指定
            String stationFilePath = "station.txt";
            // ★ここに人口メッシュCSVが入っているフォルダのパスを指定してください
            String populationDataDir = "population_data"; 
            
            StationMapPanel mapPanel = new StationMapPanel(stationFilePath, populationDataDir, minLat, maxLat, minLon, maxLon);
            frame.add(mapPanel, BorderLayout.CENTER);
            
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}