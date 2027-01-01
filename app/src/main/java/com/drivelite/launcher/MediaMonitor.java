package com.drivelite.launcher;

import android.content.ComponentName;
import android.content.Context;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.MediaSessionManager;
import android.os.Handler;
import java.util.*;

/** Foreground-only native media listeners. No polling service and no album art decoding. */
final class MediaMonitor {
    private final MediaSessionManager manager;
    private final ComponentName access;
    private final Handler handler;
    private final Runnable changed;
    private boolean listening, subscribed;
    private final Map<MediaSession.Token, Watch> watches = new LinkedHashMap<>();
    private final MediaSessionManager.OnActiveSessionsChangedListener listener = sessions -> replace(sessions);

    MediaMonitor(Context context, Handler handler, Runnable changed) {
        manager = (MediaSessionManager)context.getSystemService(Context.MEDIA_SESSION_SERVICE);
        access = new ComponentName(context, MediaAccess.class);
        this.handler = handler;
        this.changed = changed;
    }

    /** One-shot user-initiated check from Settings; no listener or polling needed. */
    List<MediaController> snapshot() {
        if(manager==null)return null;
        try{return manager.getActiveSessions(access);}catch(RuntimeException e){return null;}
    }
    boolean isListening() { return listening; }
    boolean isSubscribed() { return subscribed; }
    void start() {
        if(listening||manager==null)return;
        // Some legacy ROMs allow session enumeration even when the NLS callback
        // or native session-list registration is unavailable.
        try {
            List<MediaController> snapshot=manager.getActiveSessions(access);
            listening=true;
            try {
                manager.addOnActiveSessionsChangedListener(listener,access,handler);
                subscribed=true;
            }catch(RuntimeException ignored){}
            replace(snapshot);
        }catch(RuntimeException e){stop();}
    }
    void refresh() {
        if(!listening)return;
        try { replace(manager.getActiveSessions(access)); }
        catch (RuntimeException e) { stop(); changed.run(); }
    }
    List<MediaController> sessions() {
        List<MediaController> result = new ArrayList<>();
        for (Watch watch : watches.values()) result.add(watch.controller);
        return result;
    }
    private void replace(List<MediaController> sessions) {
        if (!listening) return;
        Map<MediaSession.Token, Watch> next = new LinkedHashMap<>();
        if (sessions != null) for (MediaController c : sessions) {
            if (c == null) continue;
            MediaSession.Token token = c.getSessionToken();
            if (next.containsKey(token)) continue;
            Watch watch = watches.remove(token);
            if (watch == null) {
                watch = new Watch(c);
                try { c.registerCallback(watch.callback, handler); }
                catch (RuntimeException ignored) { /* Registry still has a snapshot. */ }
            }
            next.put(token, watch);
        }
        for (Watch watch : watches.values()) watch.close();
        watches.clear();
        watches.putAll(next);
        changed.run();
    }
    void stop() {
        if (subscribed && manager != null) {
            try { manager.removeOnActiveSessionsChangedListener(listener); } catch (RuntimeException ignored) {}
        }
        listening = subscribed = false;
        for (Watch watch : watches.values()) watch.close();
        watches.clear();
    }
    private final class Watch {
        final MediaController controller;
        final MediaController.Callback callback = new MediaController.Callback() {
            private void notifyChange() {
                if (listening && watches.get(controller.getSessionToken()) == Watch.this) changed.run();
            }
            @Override public void onMetadataChanged(android.media.MediaMetadata metadata) { notifyChange(); }
            @Override public void onQueueChanged(java.util.List<android.media.session.MediaSession.QueueItem> queue) { notifyChange(); }
            @Override public void onPlaybackStateChanged(android.media.session.PlaybackState state) { notifyChange(); }
            @Override public void onSessionDestroyed() {
                if (listening && watches.get(controller.getSessionToken()) == Watch.this) {
                    watches.remove(controller.getSessionToken());
                    close();
                    changed.run();
                }
            }
        };
        Watch(MediaController c) { controller = c; }
        void close() { try { controller.unregisterCallback(callback); } catch (RuntimeException ignored) {} }
    }
}
