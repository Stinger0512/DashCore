package com.drivelite.launcher;

/** Testable selection/migration policy; no Android or media dependencies. */
final class MediaPolicy {
    static final int ACCESS_UNKNOWN=-1, ACCESS_DENIED=0, ACCESS_GRANTED=1;
    /** Older head units store enabled listeners as colon-separated flattened components. */
    static boolean enabledListener(String enabled,String pkg,String cls) {
        if(enabled==null||pkg==null||cls==null)return false;
        String full=pkg+"/"+cls;
        String shortName=cls.startsWith(pkg+".")?pkg+"/"+cls.substring(pkg.length()):full;
        for(String component:enabled.split(":"))
            if(full.equals(component)||shortName.equals(component))return true;
        return false;
    }
    static int accessState(Boolean platformGranted,boolean settingsReadable,boolean listed) {
        if(Boolean.TRUE.equals(platformGranted)||(settingsReadable&&listed))return ACCESS_GRANTED;
        if(Boolean.FALSE.equals(platformGranted)||settingsReadable)return ACCESS_DENIED;
        return ACCESS_UNKNOWN;
    }
    static boolean promptForAccess(int state,boolean sessionsAvailable) {
        return state==ACCESS_DENIED&&!sessionsAvailable;
    }
    static final String METROLIST = "com.metrolist.music";
    static final String NEWPIPE = "org.schabi.newpipe";
    static String defaultMediaPackage(String key) {
        return "music".equals(key) ? METROLIST : NEWPIPE;
    }
    static boolean legacyDefault(String key, String pkg) {
        return ("music".equals(key) && NEWPIPE.equals(pkg)) ||
                ("video".equals(key) && METROLIST.equals(pkg));
    }
    static boolean isOfflineChoice(String pkg) {
        return pkg!=null&&!pkg.isEmpty()&&!METROLIST.equals(pkg)&&!NEWPIPE.equals(pkg);
    }
    static String selectedPackage(boolean offline,String pkg) {
        return offline?(isOfflineChoice(pkg)?pkg:""):METROLIST;
    }
    static boolean likelyOfflineLabel(String label) {
        String n=label==null?"":label.toLowerCase(java.util.Locale.ROOT);
        return n.equals("music")||n.contains("music player")||n.contains("audio player")||n.equals("vlc")||n.equals("poweramp")||n.equals("musicolet")||n.equals("audioplayer")||n.equals("vanilla music")||n.equals("local music")||n.equals("offline music");
    }
    static boolean handoffReady(boolean title, boolean queue, boolean playAction, boolean pausedOrStopped) {
        return (title || queue) && playAction && pausedOrStopped;
    }
    /** A manual Online/Offline choice keeps the card targeted to that player,
     * rather than a previously playing or unrelated session stealing Play. */
    static int rankForSource(String pkg,String preferred,String last,boolean playing,boolean starting,boolean hasSong,boolean pinned){
        if(pinned&&!pkg.equals(preferred))return -1;
        return rank(pkg,preferred,last,playing,starting,hasSong);
    }
    /** A playing app wins; idle unrelated sessions must never steal the preferred Play button. */
    static int rank(String pkg, String preferred, String last, boolean playing, boolean starting, boolean hasSong) {
        if (playing) return 100;
        if (starting) return 90;
        if (pkg.equals(preferred)) return 60;
        // A previously paused, different source must not steal the selected player.
        return -1;
    }
}
