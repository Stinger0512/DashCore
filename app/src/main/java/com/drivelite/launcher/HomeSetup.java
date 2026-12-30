package com.drivelite.launcher;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.provider.Settings;

/** Use the platform's user-confirmed Home selection, never change OEM preferences silently. */
final class HomeSetup {
    static String resolvedPackage(Context c) {
        try {
            ResolveInfo r = c.getPackageManager().resolveActivity(
                new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
                PackageManager.MATCH_DEFAULT_ONLY);
            return r == null || r.activityInfo == null ? "" : r.activityInfo.packageName;
        } catch (RuntimeException e) { return ""; }
    }
    static boolean isDefault(Context c) {
        return c.getPackageName().equals(resolvedPackage(c));
    }
    static boolean request(Activity a, int requestCode) {
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                RoleManager roles = a.getSystemService(RoleManager.class);
                if (roles != null && roles.isRoleAvailable(RoleManager.ROLE_HOME)
                    && !roles.isRoleHeld(RoleManager.ROLE_HOME)) {
                    a.startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_HOME), requestCode);
                    return true;
                }
            } catch (RuntimeException ignored) {}
        }
        for (String action : new String[]{Settings.ACTION_HOME_SETTINGS,
                Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS, Settings.ACTION_SETTINGS}) {
            try { a.startActivity(new Intent(action)); return true; }
            catch (RuntimeException ignored) {}
        }
        return false;
    }
}
