package com.drivelite.launcher;

import java.util.Locale;

/** Restricted release naming and numeric version comparison; usable in plain JVM tests. */
final class UpdatePolicy {
    static final String PROJECT="Stinger0512/DashCore", LEGACY_PROJECT="Stinger0512/DriveLite";
    static final String REPO="https://github.com/"+PROJECT, LEGACY_REPO="https://github.com/"+LEGACY_PROJECT;
    static final String RELEASES="https://api.github.com/repos/"+PROJECT+"/releases?per_page=20";
    static final String LEGACY_RELEASES="https://api.github.com/repos/"+LEGACY_PROJECT+"/releases?per_page=20";
    interface ReleaseQuery<T>{T fetch(String address) throws Exception;}
    /** Only retry the explicitly approved legacy address on a failed request.
     * A successful response without an update is authoritative; do not poll twice. */
    static <T> T withRepositoryFallback(ReleaseQuery<T> query) throws Exception {
        try{return query.fetch(RELEASES);}
        catch(Exception primary){
            if(primary instanceof InterruptedException || Thread.currentThread().isInterrupted())throw primary;
            try{return query.fetch(LEGACY_RELEASES);}
            catch(Exception legacy){if(legacy!=primary)legacy.addSuppressed(primary);throw legacy;}
        }
    }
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
    static String assetName(String tag){return validTag(tag)?"DashCore-"+tag+".apk":"";}
    static String roadDeckAssetName(String tag){return validTag(tag)?"RoadDeck-"+tag+".apk":"";}
    static String legacyAssetName(String tag){return validTag(tag)?"DriveLite-"+tag+"-test.apk":"";}
    static int assetRank(String tag,String name){
        if(!validTag(tag))return 0;
        if(assetName(tag).equals(name))return 3;
        if(roadDeckAssetName(tag).equals(name))return 2;
        return legacyAssetName(tag).equals(name)?1:0;
    }
    static boolean trustedAsset(String tag,String name,String url,long size,String digest){
        if(assetRank(tag,name)==0)return false;
        String path="/releases/download/"+tag+"/"+name;
        return ((REPO+path).equals(url)||(LEGACY_REPO+path).equals(url))&&
            size>0&&size<=MAX_APK&&digest!=null&&digest.matches("sha256:[0-9a-fA-F]{64}");
    }
    static boolean digestMatches(String expected,String actual){
        return expected!=null&&expected.matches("sha256:[0-9a-fA-F]{64}")&&actual!=null&&
            expected.substring(7).toLowerCase(Locale.ROOT).equals(actual.toLowerCase(Locale.ROOT));
    }
}
