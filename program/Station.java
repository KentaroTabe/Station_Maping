// Station.java
public class Station {
    private String lineName;
    private String stationName;
    private double latitude;
    private double longitude;

    public Station(String lineName, String stationName, double latitude, double longitude) {
        this.lineName = lineName;
        this.stationName = stationName;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    @Override
    public String toString() {
        return "Station{" +
               "lineName='" + lineName + '\'' +
               ", stationName='" + stationName + '\'' +
               ", latitude=" + latitude +
               ", longitude=" + longitude +
               '}';
    }
}