package com.drivelite.launcher;

/** Pure policy for the vendor media-only compatibility path. Protocol references in CREDITS.md. */
final class JancarPolicy {
    static final String PLAYER="com.jancar.music";
    static final int UNKNOWN=-1, LOCAL=0, STOPPED=1, PAUSED=2, PLAYING=3;
    static final int PLAY=15, PAUSE=16, PREVIOUS=18, NEXT=19;

    static boolean selected(boolean offline,String pkg) { return offline&&PLAYER.equals(pkg); }
    static boolean local(int source) { return source==LOCAL; }
    static boolean known(int state) { return state==STOPPED||state==PAUSED||state==PLAYING; }
    /** Never issue vendor-global commands for unknown/nonlocal sources or unspecified playback state. */
    static int command(int activeSource,int state,String action) {
        if(!local(activeSource)||!known(state))return UNKNOWN;
        if("prev".equals(action))return PREVIOUS;
        if("next".equals(action))return NEXT;
        if("toggle".equals(action))return state==PLAYING?PAUSE:PLAY;
        return UNKNOWN;
    }
}
