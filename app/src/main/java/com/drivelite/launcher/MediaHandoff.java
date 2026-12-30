package com.drivelite.launcher;

import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.SystemClock;
import java.util.List;

/** Brief continuation of an explicit Play tap after opening the selected player's UI.
 * Runs only through the existing, optional notification listener; never at boot.
 */
final class MediaHandoff {
    private final Handler handler;
    private final String pkg;
    private final MediaMonitor monitor;
    private final Runnable finished;
    private boolean stopped, sent;
    private long readyAfter;
    private final Runnable deadline = this::stop;
    private final Runnable recheck = () -> { if (!stopped) monitorRefresh(); };
    MediaHandoff(Context c, Handler h, String pkg, Runnable finished) {
        handler = h; this.pkg = pkg; this.finished = finished;
        monitor = new MediaMonitor(c, h, this::check);
    }
    void start() {
        readyAfter = SystemClock.uptimeMillis() + 1200;
        handler.postDelayed(deadline, 12000);
        handler.postDelayed(recheck, 1200);
        handler.postDelayed(recheck, 3000);
        handler.postDelayed(recheck, 6000);
        monitor.start();
    }
    private void monitorRefresh() { monitor.refresh(); check(); }
    private void check() {
        if (stopped || sent || SystemClock.uptimeMillis() < readyAfter) return;
        if (MediaAccess.instance == null) { stop(); return; }
        try {
            List<MediaController> sessions = monitor.sessions();
            MediaController target = null;
            for (MediaController c : sessions) {
                PlaybackState s = c.getPlaybackState();
                if (MediaResume.starting(s)) { stop(); return; } // don't interrupt playback
                if (!pkg.equals(c.getPackageName()) || s == null) continue;
                MediaMetadata m = c.getMetadata();
                boolean hasTitle = m != null && m.getString(MediaMetadata.METADATA_KEY_TITLE) != null
                    && !m.getString(MediaMetadata.METADATA_KEY_TITLE).isEmpty();
                boolean hasQueue = c.getQueue() != null && !c.getQueue().isEmpty();
                if (MediaPolicy.handoffReady(hasTitle, hasQueue,
                    (s.getActions() & (PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PLAY_PAUSE)) != 0,
                    s.getState() == PlaybackState.STATE_PAUSED || s.getState() == PlaybackState.STATE_STOPPED)) target = c;
            }
            if(target != null) {
                sent = true;
                target.getTransportControls().play();
                stop(); // one command; no playback loop
            }
        } catch (RuntimeException ignored) { stop(); }
    }
    void stop() {
        if(stopped) return;
        stopped = true;
        handler.removeCallbacks(deadline);
        handler.removeCallbacks(recheck);
        monitor.stop();
        finished.run();
    }
}
