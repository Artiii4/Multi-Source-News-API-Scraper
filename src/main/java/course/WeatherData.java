package course;

import com.fasterxml.jackson.annotation.JsonProperty;

public class WeatherData {
    @JsonProperty("location")
    private Location location;
    @JsonProperty("current")
    private WeatherCurrent current;

    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
    public WeatherCurrent getCurrent() { return current; }
    public void setCurrent(WeatherCurrent current) { this.current = current; }

    public static class Location {
        @JsonProperty("name")
        private String name;
        @JsonProperty("region")
        private String region;
        @JsonProperty("country")
        private String country;
        @JsonProperty("lat")
        private double lat;
        @JsonProperty("lon")
        private double lon;
        @JsonProperty("tz_id")
        private String tz_id;
        @JsonProperty("localtime_epoch")
        private long localtime_epoch;
        @JsonProperty("localtime")
        private String localtime;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getRegion() { return region; }
        public void setRegion(String region) { this.region = region; }
        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }
        public double getLat() { return lat; }
        public void setLat(double lat) { this.lat = lat; }
        public double getLon() { return lon; }
        public void setLon(double lon) { this.lon = lon; }
        public String getTzId() { return tz_id; }
        public void setTzId(String tz_id) { this.tz_id = tz_id; }
        public long getLocaltimeEpoch() { return localtime_epoch; }
        public void setLocaltimeEpoch(long localtime_epoch) { this.localtime_epoch = localtime_epoch; }
        public String getLocaltime() { return localtime; }
        public void setLocaltime(String localtime) { this.localtime = localtime; }
    }

    public static class WeatherCurrent {
        @JsonProperty("temp_c")
        private double tempC;
        @JsonProperty("condition")
        private Condition condition;
        @JsonProperty("wind_kph")
        private double windKph;
        @JsonProperty("humidity")
        private int humidity;
        @JsonProperty("last_updated")
        private String lastUpdated;
        @JsonProperty("last_updated_epoch")
        private long last_updated_epoch;

        public double getTempC() { return tempC; }
        public void setTempC(double tempC) { this.tempC = tempC; }
        public Condition getCondition() { return condition; }
        public void setCondition(Condition condition) { this.condition = condition; }
        public double getWindKph() { return windKph; }
        public void setWindKph(double windKph) { this.windKph = windKph; }
        public int getHumidity() { return humidity; }
        public void setHumidity(int humidity) { this.humidity = humidity; }
        public String getLastUpdated() { return lastUpdated; }
        public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
        public long getLastUpdatedEpoch() { return last_updated_epoch; }
        public void setLastUpdatedEpoch(long last_updated_epoch) { this.last_updated_epoch = last_updated_epoch; }

        public static class Condition {
            @JsonProperty("text")
            private String text;

            public String getText() { return text; }
            public void setText(String text) { this.text = text; }
        }
    }
}