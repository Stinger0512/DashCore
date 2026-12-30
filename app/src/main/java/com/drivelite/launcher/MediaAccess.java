package com.drivelite.launcher;
import android.service.notification.NotificationListenerService;
/** Optional connection needed to access Android media sessions; no notification content is read. */
public class MediaAccess extends NotificationListenerService {
    static volatile MediaAccess instance;
    @Override public void onListenerConnected(){super.onListenerConnected();instance=this;}
    @Override public void onListenerDisconnected(){if(instance==this)instance=null;super.onListenerDisconnected();}
    @Override public void onDestroy(){if(instance==this)instance=null;super.onDestroy();}
}
