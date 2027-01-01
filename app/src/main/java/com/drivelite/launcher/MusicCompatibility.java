package com.drivelite.launcher;

/** Capabilities advertised by the actual selected player, not a package-name allowlist.
 * Detection is advisory: a declared action is not proof that firmware executes it. */
final class MusicCompatibility {
    static final int TITLE=1, STATE=2, PLAY=4, PAUSE=8, PREVIOUS=16, NEXT=32;
    static final int COMPLETE=TITLE|STATE|PLAY|PAUSE|PREVIOUS|NEXT;
    static final int NONE=0, PARTIAL=1, READY=2;
    static int capabilities(boolean title,boolean state,boolean play,boolean pause,boolean previous,boolean next){
        return (title?TITLE:0)|(state?STATE:0)|(play?PLAY:0)|(pause?PAUSE:0)|(previous?PREVIOUS:0)|(next?NEXT:0);
    }
    static int rating(int flags){
        return (flags&COMPLETE)==COMPLETE?READY:(flags&COMPLETE)==0?NONE:PARTIAL;
    }
    static boolean has(int flags,int required){return (flags&required)==required;}
}
