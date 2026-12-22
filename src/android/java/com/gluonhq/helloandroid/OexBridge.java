package com.gluonhq.helloandroid;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.XmlResourceParser;
import android.os.Bundle;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

/**
 * Descubre paquetes de motores UCI compatibles con OEX (Open Exchange) instalados
 * en el dispositivo y escribe el índice en {@code <dataDir>/.chessforge-fx/oex_engines.txt}.
 */
public final class OexBridge {

    private static final String TAG = "OexBridge";
    private static final String ACTION_OEX_ENGINE = "intent.chess.provider.ENGINE";
    private static final String INDEX_DIR = ".chessforge-fx";
    private static final String INDEX_FILE = "oex_engines.txt";

    private OexBridge() {
    }

    public static void discoverAndWrite(Context context) {
        if (context == null) {
            return;
        }
        StringBuilder salida = new StringBuilder();
        Set<String> procesados = new LinkedHashSet<>();

        try {
            PackageManager pm = context.getPackageManager();
            Intent intent = new Intent(ACTION_OEX_ENGINE);

            procesarLista(pm, pm.queryIntentActivities(intent, PackageManager.GET_META_DATA), procesados, salida);
            procesarLista(pm, pm.queryIntentServices(intent, PackageManager.GET_META_DATA), procesados, salida);
            procesarLista(pm, pm.queryIntentContentProviders(intent, PackageManager.GET_META_DATA), procesados, salida);
        } catch (Throwable ex) {
            Log.w(TAG, "Error descubriendo motores OEX", ex);
        }

        try {
            File dir = new File(context.getApplicationInfo().dataDir, INDEX_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File indexFile = new File(dir, INDEX_FILE);
            try (OutputStreamWriter writer = new OutputStreamWriter(
                    new FileOutputStream(indexFile, false), StandardCharsets.UTF_8)) {
                writer.write(salida.toString());
            }
            Log.i(TAG, "Motores OEX escritos en " + indexFile.getAbsolutePath() + " (" + procesados.size() + " paquetes)");
        } catch (Throwable ex) {
            Log.w(TAG, "No se pudo escribir el índice OEX", ex);
        }
    }

    private static void procesarLista(
            PackageManager pm,
            List<ResolveInfo> resolved,
            Set<String> procesados,
            StringBuilder salida
    ) {
        if (resolved == null) {
            return;
        }
        for (ResolveInfo info : resolved) {
            ApplicationInfo appInfo = obtenerAppInfo(info);
            if (appInfo == null) {
                continue;
            }
            String pkg = appInfo.packageName;
            if (!procesados.add(pkg)) {
                continue;
            }
            Bundle metaData = obtenerMetaData(info);
            String label = String.valueOf(info.loadLabel(pm));
            appendEnginesFromPackage(pm, pkg, appInfo, metaData, label, salida);
        }
    }

    private static ApplicationInfo obtenerAppInfo(ResolveInfo info) {
        if (info.activityInfo != null) {
            return info.activityInfo.applicationInfo;
        }
        if (info.serviceInfo != null) {
            return info.serviceInfo.applicationInfo;
        }
        if (info.providerInfo != null) {
            return info.providerInfo.applicationInfo;
        }
        return null;
    }

    private static Bundle obtenerMetaData(ResolveInfo info) {
        if (info.activityInfo != null) {
            return info.activityInfo.metaData;
        }
        if (info.serviceInfo != null) {
            return info.serviceInfo.metaData;
        }
        if (info.providerInfo != null) {
            return info.providerInfo.metaData;
        }
        return null;
    }

    private static void appendEnginesFromPackage(
            PackageManager pm,
            String pkg,
            ApplicationInfo appInfo,
            Bundle metaData,
            String label,
            StringBuilder salida
    ) {
        String nativeDir = appInfo.nativeLibraryDir;
        if (nativeDir == null) {
            return;
        }

        boolean encontrado = false;

        if (metaData != null) {
            for (String key : metaData.keySet()) {
                Object val = metaData.get(key);
                if (val instanceof Integer) {
                    int resId = (Integer) val;
                    if (resId != 0) {
                        try {
                            XmlResourceParser parser = pm.getXml(pkg, resId, appInfo);
                            if (parser != null && parseEngineXml(parser, pkg, nativeDir, salida)) {
                                encontrado = true;
                            }
                        } catch (Throwable ignorada) {
                            // No todos los meta-data apuntan a un XML.
                        }
                    }
                }
            }
        }

        if (!encontrado) {
            try (InputStream assetStream = pm.getResourcesForApplication(appInfo).getAssets().open("engines.xml")) {
                XmlPullParser parser = XmlPullParserFactory.newInstance().newPullParser();
                parser.setInput(assetStream, "UTF-8");
                if (parseEngineXml(parser, pkg, nativeDir, salida)) {
                    encontrado = true;
                }
            } catch (Throwable ignorada) {
                // Muchos paquetes OEX no incluyen assets/engines.xml.
            }
        }

        if (!encontrado) {
            File libDir = new File(nativeDir);
            File[] libs = libDir.listFiles();
            if (libs != null) {
                for (File lib : libs) {
                    String name = lib.getName();
                    if (name.startsWith("lib") && name.endsWith(".so")) {
                        String displayName = (label != null && !label.isEmpty()) ? label : name;
                        appendEntry(salida, pkg + ":" + lib.getAbsolutePath(), displayName + " (" + name + ")", pkg, lib.getAbsolutePath());
                    }
                }
            }
        }
    }

    private static boolean parseEngineXml(
            XmlPullParser parser,
            String pkg,
            String nativeDir,
            StringBuilder salida
    ) throws Exception {
        boolean found = false;
        int event = parser.getEventType();
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && "engine".equals(parser.getName())) {
                String name = parser.getAttributeValue(null, "name");
                String filename = parser.getAttributeValue(null, "filename");
                if (filename != null && !filename.isEmpty()) {
                    File bin = new File(nativeDir, filename);
                    if (bin.exists()) {
                        String displayName = (name != null && !name.isEmpty()) ? name : filename;
                        appendEntry(salida, pkg + ":" + bin.getAbsolutePath(), displayName, pkg, bin.getAbsolutePath());
                        found = true;
                    }
                }
            }
            event = parser.next();
        }
        return found;
    }

    private static void appendEntry(StringBuilder sb, String id, String name, String pkg, String path) {
        sb.append(clean(id)).append('|')
                .append(clean(name)).append('|')
                .append(clean(pkg)).append('|')
                .append(clean(path)).append('\n');
    }

    private static String clean(String value) {
        return value == null ? "" : value.replace('|', ' ').replace('\n', ' ').replace('\r', ' ').trim();
    }
}
