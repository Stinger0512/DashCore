package com.drivelite.launcher;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.*;
import android.media.session.MediaController;
import android.os.SystemClock;
import android.view.KeyEvent;

/** Explicit, user-triggered compatibility path for local players without a MediaSession.
 * Never sends global media keys or undocumented manufacturer broadcasts. */
final class MediaButtons {
    private static int key(String action) {
        if("prev".equals(action))return KeyEvent.KEYCODE_MEDIA_PREVIOUS;
        if("next".equals(action))return KeyEvent.KEYCODE_MEDIA_NEXT;
        return KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE;
    }
    private static KeyEvent event(long now,int phase,int key) {
        return new KeyEvent(now,now,phase,key,0);
    }
    static boolean session(MediaController controller,String pkg,String action) {
        if(controller==null||!pkg.equals(controller.getPackageName()))return false;
        long now=SystemClock.uptimeMillis();int key=key(action);
        boolean accepted=false;
        try {
            accepted=controller.dispatchMediaButtonEvent(event(now,KeyEvent.ACTION_DOWN,key));
            if(accepted)controller.dispatchMediaButtonEvent(event(now,KeyEvent.ACTION_UP,key));
        }catch(RuntimeException ignored){}
        return accepted;
    }
    private static boolean eligible(Context c,String pkg,ComponentInfo info,String permission) {
        return info!=null&&pkg.equals(info.packageName)&&info.name!=null&&info.exported&&info.enabled&&
            (permission==null||permission.isEmpty()||c.checkCallingOrSelfPermission(permission)==PackageManager.PERMISSION_GRANTED);
    }
    static boolean send(Context context,String pkg,String action) {
        if(!MediaPolicy.isOfflineChoice(pkg))return false;
        boolean sent=false;
        try {
            PackageManager pm=context.getPackageManager();
            Intent query=new Intent(Intent.ACTION_MEDIA_BUTTON).setPackage(pkg);
            ComponentName target=null;
            boolean service=false;
            // Prefer the player's standard broadcast receiver. Reject ambiguity.
            for(ResolveInfo ri:pm.queryBroadcastReceivers(query,0)) {
                ActivityInfo a=ri.activityInfo;
                if(a==null||!eligible(context,pkg,a,a.permission))continue;
                if(target!=null)return false;
                target=new ComponentName(a.packageName,a.name);
            }
            if(target==null) {
                for(ResolveInfo ri:pm.queryIntentServices(query,0)) {
                    ServiceInfo s=ri.serviceInfo;
                    if(s==null||!eligible(context,pkg,s,s.permission))continue;
                    if(target!=null)return false;
                    target=new ComponentName(s.packageName,s.name);
                }
                service=true;
            }
            if(target==null)return false;
            long now=SystemClock.uptimeMillis();int key=key(action);
            Intent down=new Intent(Intent.ACTION_MEDIA_BUTTON).setComponent(target)
                .putExtra(Intent.EXTRA_KEY_EVENT,event(now,KeyEvent.ACTION_DOWN,key));
            Intent up=new Intent(Intent.ACTION_MEDIA_BUTTON).setComponent(target)
                .putExtra(Intent.EXTRA_KEY_EVENT,event(now,KeyEvent.ACTION_UP,key));
            if(service) {
                sent=context.startService(down)!=null;
                if(sent)context.startService(up);
            } else {
                context.sendBroadcast(down);sent=true;
                context.sendBroadcast(up);
            }
        }catch(RuntimeException ignored){}
        // Delivery is not proof of playback. Keep the card honest until a real session appears.
        return sent;
    }
}
