package com.gluonhq.helloandroid;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

/**
 * Se ejecuta automáticamente al iniciar la aplicación Android (antes de MainActivity
 * y antes de GraalVM) para descubrir motores OEX sin modificar MainActivity.java.
 */
public final class OexInitProvider extends ContentProvider {

    private static final String TAG = "OexInitProvider";

    @Override
    public boolean onCreate() {
        Context context = getContext();
        if (context != null) {
            Log.i(TAG, "Ejecutando descubrimiento inicial de motores OEX...");
            OexBridge.discoverAndWrite(context);
        }
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
