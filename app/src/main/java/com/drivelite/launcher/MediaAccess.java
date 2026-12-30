package com.drivelite.launcher;
import android.os.Handler;
import android.os.Looper;
import android.service.notification.NotificationListenerService;
/** Optional connection needed to access Android media sessions; no notification content is read. */
public class MediaAccess extends NotificationListenerService {
    static volatile MediaAccess instance;
    private MediaHandoff handoff;
    void requestHandoff(String pkg) {
        cancelHandoff();
        handoff = new MediaHandoff(this, new Handler(Looper.getMainLooper()), pkg, () -> handoff = null);
        handoff.start();
    }
    void cancelHandoff() {
        if (handoff != null) { handoff.stop(); handoff = null; }
    }
    @Override public void onListenerConnected(){super.onListenerConnected();instance=this;}
    @Override public void onListenerDisconnected(){cancelHandoff();if(instance==this)instance=null;super.onListenerDisconnected();}
    @Override public void onDestroy(){cancelHandoff();if(instance==this)instance=null;super.onDestroy();}
}
