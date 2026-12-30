package com.drivelite.launcher;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.pm.ActivityInfo;
import android.media.browse.MediaBrowser;
import android.media.browse.MediaBrowser.ConnectionCallback;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.SystemClock;
import android.view.KeyEvent;
import java.util.List;

/** A bounded, user-triggered cold resume through the chosen player's public Android interfaces. */
final class MediaResume {
    interface Result { void finished(boolean started); }
    private final Context context;
    private final Handler ui;
    private final String pkg;
    private final Result result;
    private MediaBrowser browser;
    private MediaController controller;
    private boolean done, sent;
    private final MediaController.Callback controllerCallback = new MediaController.Callback() {
        @Override public void onPlaybackStateChanged(PlaybackState state) {
            if (sent && starting(state)) finish(true);
        }
        @Override public void onSessionDestroyed() { if (sent) finish(false); }
    };
    private final Runnable connectTimeout = () -> {
        if (!done && !sent) tryMediaButton();
    };
    private final Runnable playTimeout = () -> {
        if (!done) {
            boolean started = false;
            try { started = controller != null && starting(controller.getPlaybackState()); }
            catch (RuntimeException ignored) {}
            finish(started);
        }
    };

    MediaResume(Context context, Handler ui, String pkg, Result result) {
        this.context = context;
        this.ui = ui;
        this.pkg = pkg;
        this.result = result;
    }
    private boolean allowed(String permission) {
        return permission == null || permission.isEmpty() ||
            context.checkCallingOrSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
    }
    static boolean playing(PlaybackState s) {
        return s != null && s.getState() == PlaybackState.STATE_PLAYING;
    }
    static boolean starting(PlaybackState s) {
        return playing(s) || s != null &&
            (s.getState() == PlaybackState.STATE_BUFFERING || s.getState() == PlaybackState.STATE_CONNECTING);
    }
    void start(MediaController existing) {
        if (done) return;
        if (existing != null && pkg.equals(existing.getPackageName())) {
            try { play(existing); }
            catch (RuntimeException e) { finish(false); }
            return;
        }
        try {
            List<ResolveInfo> services = context.getPackageManager().queryIntentServices(
                new Intent("android.media.browse.MediaBrowserService").setPackage(pkg), 0);
            for (ResolveInfo ri : services) {
                ServiceInfo s = ri.serviceInfo;
                if (s == null || !pkg.equals(s.packageName) || !s.exported || !allowed(s.permission)) continue;
                ComponentName component = new ComponentName(s.packageName, s.name);
                browser = new MediaBrowser(context, component, new ConnectionCallback() {
                    @Override public void onConnected() {
                        if (done || sent || browser == null) return;
                        try {
                            controller = new MediaController(context, browser.getSessionToken());
                            if (!pkg.equals(controller.getPackageName())) { tryMediaButton(); return; }
                            play(controller);
                        } catch (RuntimeException e) {
                            if (sent) finish(false); else tryMediaButton();
                        }
                    }
                    @Override public void onConnectionFailed() { if (!done && !sent) tryMediaButton(); }
                    @Override public void onConnectionSuspended() { if (!done && !sent) tryMediaButton(); }
                }, null);
                browser.connect();
                ui.postDelayed(connectTimeout, 3500);
                return;
            }
        } catch (RuntimeException ignored) {}
        tryMediaButton();
    }
    private void play(MediaController c) {
        controller = c;
        controller.registerCallback(controllerCallback, ui);
        ui.removeCallbacks(connectTimeout);
        sent = true;
        controller.getTransportControls().play();
        if (!done) {
            ui.postDelayed(playTimeout, 10000);
            if (starting(controller.getPlaybackState())) finish(true);
        }
    }
    /** Never dispatch a global media key: it could start an unrelated OEM player. */
    private void tryMediaButton() {
        if (done || sent) return;
        releaseBrowser();
        ui.removeCallbacks(connectTimeout);
        try {
            PackageManager pm = context.getPackageManager();
            Intent query = new Intent(Intent.ACTION_MEDIA_BUTTON).setPackage(pkg);
            List<ResolveInfo> receivers = pm.queryBroadcastReceivers(query, 0);
            ActivityInfo target = null;
            for (ResolveInfo ri : receivers) {
                ActivityInfo a = ri.activityInfo;
                if (a == null || !pkg.equals(a.packageName) || !a.exported || !allowed(a.permission)) continue;
                if (target != null) { finish(false); return; } // ambiguous, let the user open the app
                target = a;
            }
            if (target == null) { finish(false); return; }
            Intent play = new Intent(Intent.ACTION_MEDIA_BUTTON).setComponent(
                new ComponentName(target.packageName, target.name));
            long now = SystemClock.uptimeMillis();
            play.putExtra(Intent.EXTRA_KEY_EVENT, new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY, 0));
            sent = true;
            context.sendBroadcast(play);
            ui.postDelayed(playTimeout, 10000);
        } catch (RuntimeException e) { finish(false); }
    }
    void observe(MediaController c) {
        if (done || c == null || !pkg.equals(c.getPackageName())) return;
        try { if (starting(c.getPlaybackState())) finish(true); } catch (RuntimeException ignored) {}
    }
    private void releaseBrowser() {
        if (controller != null) {
            try { controller.unregisterCallback(controllerCallback); } catch (RuntimeException ignored) {}
            controller = null;
        }
        if (browser != null) {
            try { browser.disconnect(); } catch (RuntimeException ignored) {}
            browser = null;
        }
    }
    void cancel() {
        done = true;
        ui.removeCallbacks(connectTimeout);
        ui.removeCallbacks(playTimeout);
        releaseBrowser();
    }
    private void finish(boolean started) {
        if (done) return;
        cancel();
        result.finished(started);
    }
}
