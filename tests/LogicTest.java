package com.drivelite.launcher;
import java.util.*;
public final class LogicTest {
    private static int n;
    static void check(boolean value,String what){n++;if(!value)throw new AssertionError(what);}
    static Date at(int hour,int minute){
        Calendar c=Calendar.getInstance();c.clear();c.set(2026,Calendar.DECEMBER,29,hour,minute);return c.getTime();
    }
    public static void main(String[] args){
        Locale.setDefault(Locale.US);TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
        Date early=at(5,59),day=at(12,0),evening=at(18,0);long rise=at(7,5).getTime(),set=at(17,30).getTime();
        check(DashboardLogic.night("auto",early,0,0),"fallback before 06:00");
        check(!DashboardLogic.night("auto",at(6,0),0,0),"fallback transition");
        check(!DashboardLogic.night("auto",day,0,0),"fallback daytime");
        check(DashboardLogic.night("auto",evening,0,0),"fallback before night");
        check(DashboardLogic.night("auto",at(7,4),rise,set),"before sunrise");
        check(!DashboardLogic.night("auto",at(7,5),rise,set),"at sunrise");
        check(!DashboardLogic.night("auto",at(17,29),rise,set),"before sunset");
        check(DashboardLogic.night("auto",at(17,30),rise,set),"at sunset");
        check(!DashboardLogic.night("day",evening,rise,set),"manual day");
        check(DashboardLogic.night("night",day,rise,set),"manual night");
        check(DashboardLogic.time(at(19,42),true).equals("19:42"),"24h clock");
        check(DashboardLogic.time(at(19,42),false).equals("07:42"),"12h clock");
        check(DashboardLogic.ampm(at(19,42),false).equals("PM"),"12h period");
        check(DashboardLogic.ampm(at(19,42),true).isEmpty(),"24h no period");
        check(DashboardLogic.date(day).equals("Tuesday, 29 December"),"date");
        check(DashboardLogic.temperature(Double.NaN).equals("—°C"),"missing weather");
        check(DashboardLogic.temperature(21.6).equals("22°C"),"temperature rounding");
        check(DashboardLogic.temperature(-1.6).equals("-2°C"),"negative temperature");
        check(DashboardLogic.weather(0).equals("Clear sky"),"weather");
        check(DashboardLogic.weather(95).equals("Thunderstorm"),"thunderstorm");
        check(DashboardLogic.weatherGlyph(0,true).equals("moon"),"clear night");
        check(DashboardLogic.weatherGlyph(0,false).equals("sun"),"clear day");
        check(DashboardLogic.weatherGlyph(80,false).equals("rain"),"rain");
        check(DashboardLogic.weatherGlyph(85,false).equals("snow"),"snow");
        check(DashboardLogic.stale(100,0),"missing cache");
        check(DashboardLogic.stale(100,101),"future cache");
        check(!DashboardLogic.stale(6_000_000,5_000_000),"fresh cache");
        check(DashboardLogic.stale(9_000_000,1),"stale cache");
        check(DashboardLogic.restoredVolume(7,15)==7,"volume restore");
        check(DashboardLogic.restoredVolume(30,15)==15,"volume clamp");
        check(DashboardLogic.restoredVolume(0,15)==1,"nonzero volume restore");
        Date next=new Date(day.getTime()+86400000L);
        check(!DashboardLogic.night("auto",next,rise,set),"ignore yesterday's solar times");
        System.out.println("PASS: "+n+" dashboard logic assertions");
    }
}
