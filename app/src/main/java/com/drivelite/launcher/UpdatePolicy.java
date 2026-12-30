package com.drivelite.launcher;

import java.util.Locale;

/** Restricted release naming and numeric version comparison; usable in plain JVM tests. */
final class UpdatePolicy {
    static final String REPO="https://github.com/Stinger0512/DriveLite";
    static final long MAX_APK=20L*1024*1024;
    private static int[] parts(String version){
        if(version==null)return null;
        if(version.startsWith("v"))version=version.substring(1);
        if(!version.matches("(0|[1-9][0-9]{0,3})\\.(0|[1-9][0-9]{0,3})(\\.(0|[1-9][0-9]{0,3}))?"))return null;
        String[] p=version.split("\\.");int[] numbers=new int[3];for(int i=0;i<p.length;i++)numbers[i]=Integer.parseInt(p[i]);return numbers;
    }
    static boolean validVersion(String s){return parts(s)!=null;}
    static boolean newer(String candidate,String current){
        int[] a=parts(candidate),b=parts(current);
        if(a==null||b==null)return false;
        for(int i=0;i<a.length;i++)if(a[i]!=b[i])return a[i]>b[i];
        return false;
    }
    static boolean validTag(String s){return s!=null&&s.startsWith("v")&&validVersion(s);}
    static String assetName(String tag){return validTag(tag)?"RoadDeck-"+tag+".apk":"";}
    static String legacyAssetName(String tag){return validTag(tag)?"DriveLite-"+tag+"-test.apk":"";}
    static boolean trustedAsset(String tag,String name,String url,long size,String digest){
        return validTag(tag)&&(assetName(tag).equals(name)||legacyAssetName(tag).equals(name))&&
            (REPO+"/releases/download/"+tag+"/"+name).equals(url)&&
            size>0&&size<=MAX_APK&&digest!=null&&digest.matches("sha256:[0-9a-fA-F]{64}");
    }
    static boolean digestMatches(String expected,String actual){
        return expected!=null&&expected.matches("sha256:[0-9a-fA-F]{64}")&&actual!=null&&
            expected.substring(7).toLowerCase(Locale.ROOT).equals(actual.toLowerCase(Locale.ROOT));
    }
}
