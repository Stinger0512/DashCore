package com.drivelite.launcher;
import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.PowerManager;

/** Optional legacy boot assistance. No ACC guesses, delays, persistent watchdog or wakeup. */
public final class StartupReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent intent) {
        if (intent == null || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
        SharedPreferences p = c.getSharedPreferences("drivelite", Context.MODE_PRIVATE);
        boolean enabled = p.getBoolean("bootAssist", false);
        PowerManager power = (PowerManager)c.getSystemService(Context.POWER_SERVICE);
        KeyguardManager lock = (KeyguardManager)c.getSystemService(Context.KEYGUARD_SERVICE);
        boolean permitted = StartupPolicy.allowed(intent.getAction(), enabled, Build.VERSION.SDK_INT,
            power != null && power.isInteractive(), lock == null || lock.isKeyguardLocked());
        String result = enabled ? "Skipped (OS, screen or lock restriction)" : "Assist off";
        if (permitted) {
            if (HomeSetup.isDefault(c)) result = "Already default Home";
            else try {
                c.startActivity(new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                result = "Home launch requested";
            } catch (RuntimeException e) { result = "Firmware rejected launch"; }
        }
        p.edit().putString("lastBootResult", result).putLong("lastBootTime", System.currentTimeMillis()).apply();
    }
}
