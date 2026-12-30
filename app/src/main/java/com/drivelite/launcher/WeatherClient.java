package com.drivelite.launcher;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Locale;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONObject;

/** Small HTTPS requests, no always-running location service and no SDK/API key. */
final class WeatherClient {
    static final class Place {
        final String name; final double lat, lon;
        Place(String name, double lat, double lon) { this.name=name; this.lat=lat; this.lon=lon; }
    }
    static final class Reading {
        final double temperature; final int code; final long sunrise, sunset, fetched;
        Reading(double temperature, int code, long sunrise,long sunset) {
            this.temperature=temperature;this.code=code;this.sunrise=sunrise;this.sunset=sunset;
            fetched=System.currentTimeMillis();
        }
    }
    private static JSONObject json(String address) throws Exception {
        HttpsURLConnection c=(HttpsURLConnection)new URL(address).openConnection();
        c.setConnectTimeout(8000);c.setReadTimeout(8000);
        c.setRequestProperty("Accept","application/json");
        try {
            if(c.getResponseCode()!=200) throw new IllegalStateException("HTTP "+c.getResponseCode());
            try(InputStream in=c.getInputStream(); ByteArrayOutputStream out=new ByteArrayOutputStream()){
                byte[] b=new byte[4096];int size;
                while((size=in.read(b))!=-1){
                    if(out.size()+size>262144)throw new IllegalStateException("Response too large");
                    out.write(b,0,size);
                }
                return new JSONObject(out.toString("UTF-8"));
            }
        } finally {c.disconnect();}
    }
    static Place city(String query) throws Exception {
        JSONObject o=json("https://geocoding-api.open-meteo.com/v1/search?name="+
            URLEncoder.encode(query,"UTF-8")+"&count=5&language=en&format=json");
        JSONArray a=o.optJSONArray("results");
        if(a==null||a.length()==0) throw new IllegalArgumentException("City not found");
        JSONObject best=a.getJSONObject(0);
        // Prefer India when ambiguous, retaining region label. Coordinates are rounded for privacy.
        for(int i=0;i<a.length();i++){JSONObject p=a.getJSONObject(i);if("IN".equals(p.optString("country_code"))){best=p;break;}}
        String name=best.getString("name"), region=best.optString("admin1");
        if(!region.isEmpty())name+=", "+region;
        return new Place(name,best.getDouble("latitude"),best.getDouble("longitude"));
    }
    static Reading read(double lat,double lon) throws Exception {
        String u=String.format(Locale.US,"https://api.open-meteo.com/v1/forecast?latitude=%.2f&longitude=%.2f&current=temperature_2m,weather_code&daily=sunrise,sunset&timezone=auto&timeformat=unixtime&forecast_days=1",lat,lon);
        JSONObject obj=json(u), current=obj.getJSONObject("current"), daily=obj.getJSONObject("daily");
        return new Reading(current.getDouble("temperature_2m"),current.getInt("weather_code"),
            daily.getJSONArray("sunrise").getLong(0)*1000L,daily.getJSONArray("sunset").getLong(0)*1000L);
    }
}
