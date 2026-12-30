package com.drivelite.launcher;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Pure logic: no Android dependencies. Tests can be run with a regular JDK. */
final class DashboardLogic {
    static final String DEFAULT_CAR = "TATA PUNCH";
    static String carName(String input) {
        String value=input==null?"":input.replaceAll("[\\p{Cntrl}\\s]+"," ").trim().toUpperCase(Locale.ROOT);
        if(value.isEmpty())return DEFAULT_CAR;
        return value.codePointCount(0,value.length())>32?value.substring(0,value.offsetByCodePoints(0,32)):value;
    }
    static final long WEATHER_INTERVAL = 30 * 60 * 1000L;
    static final long STALE_AFTER = 90 * 60 * 1000L;
    static boolean night(String mode, Date now, long sunrise, long sunset) {
        if ("night".equals(mode)) return true;
        if ("day".equals(mode)) return false;
        Calendar a = Calendar.getInstance();
        a.setTime(now);
        Calendar b = Calendar.getInstance();
        b.setTimeInMillis(sunrise);
        if (sunrise > 0 && sunset > sunrise &&
            a.get(Calendar.YEAR)==b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR)==b.get(Calendar.DAY_OF_YEAR)) {
            return now.getTime() < sunrise || now.getTime() >= sunset;
        }
        return a.get(Calendar.HOUR_OF_DAY) < 6 || a.get(Calendar.HOUR_OF_DAY) >= 18;
    }
    static String time(Date now, boolean is24) {
        return new SimpleDateFormat(is24 ? "HH:mm" : "hh:mm", Locale.getDefault()).format(now);
    }
    static String ampm(Date now, boolean is24) {
        return is24 ? "" : new SimpleDateFormat("a", Locale.getDefault()).format(now);
    }
    static String date(Date now) {
        return new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now);
    }
    static String temperature(double c) {
        return Double.isNaN(c) || Double.isInfinite(c) ? "—°C" : Math.round(c) + "°C";
    }
    static String weather(int code) {
        if (code==0) return "Clear sky";
        if (code<=2 && code>=1) return "Partly cloudy";
        if (code==3) return "Overcast";
        if (code==45 || code==48) return "Fog";
        if (code>=51 && code<=57) return "Drizzle";
        if ((code>=61 && code<=67)||(code>=80 && code<=82)) return "Rain";
        if ((code>=71 && code<=77)||(code>=85 && code<=86)) return "Snow";
        if (code>=95 && code<=99) return "Thunderstorm";
        return "Weather unavailable";
    }
    static String weatherGlyph(int code, boolean night) {
        if (code==0) return night ? "moon" : "sun";
        if ((code>=71 && code<=77)||(code>=85 && code<=86)) return "snow";
        if ((code>=51 && code<=67)||(code>=80 && code<=82)||(code>=95 && code<=99)) return "rain";
        return "cloud";
    }
    static boolean stale(long now, long updated) {
        return updated <= 0 || updated > now || now - updated > STALE_AFTER;
    }
    static int saverBrightness(boolean night,int day,int dark) {return Math.max(2,Math.min(100,night?dark:day));}
    static int restoredVolume(int stored, int max) { return Math.min(Math.max(1, stored), Math.max(1, max)); }
}
