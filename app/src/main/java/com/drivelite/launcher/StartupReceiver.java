package com.drivelite.launcher;
import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.PowerManager;

/** One-shot legacy boot and app-update assistance. No ACC guessing, watchdog or wakeup. */
public final class StartupReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent intent) {
        if (intent == null) return;
        String action = intent.getAction();
        boolean update = Intent.ACTION_MY_PACKAGE_REPLACED.equals(action);
        if (!update && !Intent.ACTION_BOOT_COMPLETED.equals(action)) return;
        SharedPreferences p = c.getSharedPreferences("drivelite", Context.MODE_PRIVATE);
        boolean enabled = p.getBoolean("bootAssist", false);
        PowerManager power = (PowerManager)c.getSystemService(Context.POWER_SERVICE);
        KeyguardManager lock = (KeyguardManager)c.getSystemService(Context.KEYGUARD_SERVICE);
        boolean interactive=power!=null&&power.isInteractive();
        boolean locked=lock==null||lock.isKeyguardLocked();
        boolean isDefault=HomeSetup.isDefault(c);
        boolean permitted = update ? StartupPolicy.updateAllowed(action,isDefault,enabled,Build.VERSION.SDK_INT,interactive,locked)
            : StartupPolicy.allowed(action,enabled,Build.VERSION.SDK_INT,interactive,locked);
        String result = update ? "Skipped (Home, OS, screen or lock restriction)" : enabled ? "Skipped (OS, screen or lock restriction)" : "Assist off";
        if (permitted) {
            if (!update && isDefault) result = "Already default Home";
            else try {
                c.startActivity(new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                result = "Home launch requested";
            } catch (RuntimeException e) { result = "Firmware rejected launch"; }
        }
        if(update)p.edit().putString("lastUpdateRelaunch",result).apply();
        else p.edit().putString("lastBootResult", result).putLong("lastBootTime", System.currentTimeMillis()).apply();
    }
}
