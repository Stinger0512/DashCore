package com.drivelite.launcher;

/** No screen-on watcher: a single optional launch on a true boot of older Android. */
final class StartupPolicy {
    static boolean updateAllowed(String action,boolean defaultHome,boolean enabled,int api,boolean interactive,boolean locked) {
        return "android.intent.action.MY_PACKAGE_REPLACED".equals(action) &&
            (defaultHome||enabled) && api>=21 && api<29 && interactive && !locked;
    }
    static boolean allowed(String action, boolean enabled, int api, boolean interactive, boolean locked) {
        return "android.intent.action.BOOT_COMPLETED".equals(action) &&
            enabled && api >= 21 && api < 29 && interactive && !locked;
    }
}
