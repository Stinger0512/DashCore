package com.drivelite.launcher;

/** Testable selection/migration policy; no Android or media dependencies. */
final class MediaPolicy {
    static final String METROLIST = "com.metrolist.music";
    static final String NEWPIPE = "org.schabi.newpipe";
    static String defaultMediaPackage(String key) {
        return "music".equals(key) ? METROLIST : NEWPIPE;
    }
    static boolean legacyDefault(String key, String pkg) {
        return ("music".equals(key) && NEWPIPE.equals(pkg)) ||
                ("video".equals(key) && METROLIST.equals(pkg));
    }
    static boolean handoffReady(boolean title, boolean queue, boolean playAction, boolean pausedOrStopped) {
        return (title || queue) && playAction && pausedOrStopped;
    }
    /** A playing app wins; idle unrelated sessions must never steal the preferred Play button. */
    static int rank(String pkg, String preferred, String last, boolean playing, boolean starting, boolean hasSong) {
        if (playing) return 100;
        if (starting) return 90;
        if (pkg.equals(preferred)) return 60;
        if (hasSong && pkg.equals(last)) return 40;
        return -1;
    }
}
