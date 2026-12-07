package org.oppo.drawergroups;

import android.content.Context;
import android.content.SharedPreferences;

/** Shared configuration keys, defaults, and sanitization helpers. */
public final class Prefs {
    public static final String MODULE_PACKAGE = "org.oppo.drawergroups";
    public static final String PREFS_NAME = "drawer_prefs";
    public static final String PROVIDER_AUTHORITY = "org.oppo.drawergroups.settings";

    public static final String KEY_SPACING_PX = "spacing_px";
    public static final String KEY_GROUP_COUNT = "group_count";

    /** Default letter bar spacing in raw pixels (matches the installed APK). */
    public static final int DEFAULT_SPACING_PX = 8;
    public static final int MIN_SPACING_PX = 0;
    public static final int MAX_SPACING_PX = 24;

    /** Default number of simultaneously displayed letter groups (1, 3, or 5). */
    public static final int DEFAULT_GROUP_COUNT = 3;

    public static int sanitizeSpacingPx(int px) {
        if (px < MIN_SPACING_PX) return MIN_SPACING_PX;
        if (px > MAX_SPACING_PX) return MAX_SPACING_PX;
        return px;
    }

    public static int sanitizeGroupCount(int count) {
        if (count == 1 || count == 3 || count == 5) return count;
        return DEFAULT_GROUP_COUNT;
    }

    @SuppressWarnings("deprecation")
    public static SharedPreferences openWritablePrefs(Context context, boolean[] worldReadableOut) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_WORLD_READABLE);
            if (worldReadableOut != null && worldReadableOut.length > 0) worldReadableOut[0] = true;
            return prefs;
        } catch (SecurityException ignored) {
            if (worldReadableOut != null && worldReadableOut.length > 0) worldReadableOut[0] = false;
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    private Prefs() {}
}
