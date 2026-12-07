package org.oppo.drawergroups;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;

/** Read-only fallback provider exposing drawer preferences to the hooked launcher. */
public final class SettingsProvider extends ContentProvider {
    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        Context ctx = getContext();
        if (ctx == null) return null;
        SharedPreferences prefs = Prefs.openWritablePrefs(ctx, null);
        int spacing = Prefs.sanitizeSpacingPx(prefs.getInt(Prefs.KEY_SPACING_PX, Prefs.DEFAULT_SPACING_PX));
        int count = Prefs.sanitizeGroupCount(prefs.getInt(Prefs.KEY_GROUP_COUNT, Prefs.DEFAULT_GROUP_COUNT));
        MatrixCursor cursor = new MatrixCursor(new String[]{Prefs.KEY_SPACING_PX, Prefs.KEY_GROUP_COUNT}, 1);
        cursor.addRow(new Object[]{spacing, count});
        return cursor;
    }

    @Override public String getType(Uri uri) { return "vnd.android.cursor.item/vnd." + Prefs.PROVIDER_AUTHORITY; }
    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String selection, String[] selectionArgs) { return 0; }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) { return 0; }
}
