package com.drivelite.launcher;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

/** Optional system-granted access. Only visible notification summaries and media controls use it. */
public class MediaAccess extends NotificationListenerService {
    static volatile MediaAccess instance;
    @Override public void onListenerConnected(){super.onListenerConnected();instance=this;}
    @Override public void onListenerDisconnected(){if(instance==this)instance=null;super.onListenerDisconnected();}
    @Override public void onDestroy(){if(instance==this)instance=null;super.onDestroy();}
    static StatusBarNotification[] snapshot(){
        MediaAccess s=instance;
        if(s!=null)try{return s.getActiveNotifications();}catch(RuntimeException ignored){}
        return new StatusBarNotification[0];
    }
    static void clearDismissible(){
        MediaAccess s=instance;if(s==null)return;
        try { for(StatusBarNotification n:s.getActiveNotifications())if(n.isClearable())s.cancelNotification(n.getKey()); }
        catch(RuntimeException ignored){}
    }
}
