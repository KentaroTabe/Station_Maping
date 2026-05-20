// MeshUtils.java
import java.awt.geom.Rectangle2D;

public class MeshUtils {

    // 3次メッシュコードから緯度経度の範囲(Rectangle2D.Double)を計算して返す
    public static Rectangle2D.Double getLatLonBounds(String meshCode) {
        if (meshCode == null || meshCode.length() != 8) {
            throw new IllegalArgumentException("Invalid 3rd mesh code: " + meshCode);
        }

        // 1次メッシュ
        double lat1 = Double.parseDouble(meshCode.substring(0, 2)) / 1.5;
        double lon1 = Double.parseDouble(meshCode.substring(2, 4)) + 100.0;

        // 2次メッシュ
        double lat2 = Double.parseDouble(meshCode.substring(4, 5)) * 5.0 / 60.0;
        double lon2 = Double.parseDouble(meshCode.substring(5, 6)) * 7.5 / 60.0;

        // 3次メッシュ
        double lat3 = Double.parseDouble(meshCode.substring(6, 7)) * 30.0 / 3600.0;
        double lon3 = Double.parseDouble(meshCode.substring(7, 8)) * 45.0 / 3600.0;

        double southLat = lat1 + lat2 + lat3;
        double westLon = lon1 + lon2 + lon3;

        // 3次メッシュの幅（緯度30秒、経度45秒）
        double height = 30.0 / 3600.0;
        double width = 45.0 / 3600.0;
        
        // (x, y, width, height) -> (西端経度, 南端緯度, 経度幅, 緯度幅)
        return new Rectangle2D.Double(westLon, southLat, width, height);
    }
}