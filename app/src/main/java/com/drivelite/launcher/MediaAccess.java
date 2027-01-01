package com.drivelite.launcher;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.os.Handler;
import android.os.Looper;
import android.service.notification.NotificationListenerService;
/** Optional connection needed to access Android media sessions; no notification content is read. */
public class MediaAccess extends NotificationListenerService {
    static volatile MediaAccess instance;
    private MediaHandoff handoff;
    private static long lastRebind=-30000L;
    /** User authorization is not the same as a running service or callback. */
    static int grant(Context context) {
        ComponentName name=new ComponentName(context,MediaAccess.class);
        Boolean platformGranted=null;
        if(Build.VERSION.SDK_INT>=27)try {
            NotificationManager manager=(NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
            if(manager!=null)platformGranted=manager.isNotificationListenerAccessGranted(name);
            if(Boolean.TRUE.equals(platformGranted))return MediaPolicy.ACCESS_GRANTED;
        }catch(RuntimeException|LinkageError ignored){}
        try {
            String enabled=Settings.Secure.getString(context.getContentResolver(),"enabled_notification_listeners");
            return MediaPolicy.accessState(platformGranted,true,MediaPolicy.enabledListener(enabled,name.getPackageName(),name.getClassName()));
        }catch(RuntimeException ignored){return MediaPolicy.accessState(platformGranted,false,false);}
    }
    /** User/foreground-triggered recovery, with a cooldown; no new service or timer. */
    static void reconnect(Context context,int grant) {
        if(grant!=MediaPolicy.ACCESS_GRANTED||instance!=null||Build.VERSION.SDK_INT<24)return;
        long now=SystemClock.elapsedRealtime();
        if(now-lastRebind<30000L)return;
        lastRebind=now;
        try {requestRebind(new ComponentName(context,MediaAccess.class));}
        catch(RuntimeException|LinkageError ignored){}
    }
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
