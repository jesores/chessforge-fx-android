package com.gluonhq.helloandroid;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

/**
 * Servicio descriptor estándar OEX (Open Exchange) para exponer el binario
 * integrado {@code libstockfish11.so} mediante {@code @xml/builtin_engines}.
 */
public final class BuiltinOexService extends Service {

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
