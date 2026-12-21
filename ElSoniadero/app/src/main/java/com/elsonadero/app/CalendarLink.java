package com.elsonadero.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Anota cada sueño guardado en ErCalendário.
 *
 * Al guardar un sueño se apunta su hora como pendiente. En cuanto hay una pantalla de
 * la app visible y el móvil está desbloqueado, se abre ErCalendário con un enlace
 * "#sueno-AAAAMMDDhhmm" (varios sueños se encadenan con guiones) y la página añade
 * la nota «🌙 hh:mm · Nuevo sueño registrado» a ese día.
 *
 * Solo se abre si ErCalendário está instalado en el móvil (la app de Claude o un acceso
 * instalado que abra ese enlace). Si no lo está, los pendientes se descartan sin abrir nada.
 */
public final class CalendarLink {

    public static final String URL = "https://claude.ai/artifact/2R7hsofVVEQtaBGze81kjZ";
    private static final String PREFS = "ercalendario";
    private static final String KEY = "pendientes";

    private CalendarLink() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Apunta un sueño recién guardado para anotarlo en ErCalendário. */
    public static synchronized void markPending(Context c, long created) {
        String stamp = new SimpleDateFormat("yyyyMMddHHmm", DreamStore.ES).format(new Date(created));
        Set<String> set = new HashSet<>(prefs(c).getStringSet(KEY, new HashSet<>()));
        set.add(stamp);
        prefs(c).edit().putStringSet(KEY, set).apply();
    }

    /** Si hay sueños pendientes y el móvil está desbloqueado, abre ErCalendário. */
    public static synchronized void flush(Activity a) {
        Set<String> set = prefs(a).getStringSet(KEY, null);
        if (set == null || set.isEmpty()) return;
        if (RingActivity.isLocked(a)) return;   // se intentará al desbloquear y abrir la app
        prefs(a).edit().remove(KEY).apply();

        String pkg = installedHandler(a);
        if (pkg == null) return;                 // ErCalendário no está instalado: no se abre nada

        StringBuilder hash = new StringBuilder("#sueno");
        for (String s : new TreeSet<>(set)) hash.append('-').append(s);
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(URL + hash))
                .setPackage(pkg)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            a.startActivity(i);
        } catch (Exception ignored) {}
    }

    /**
     * Paquete de una app instalada que abre el enlace de ErCalendário y que no es un
     * navegador cualquiera (la app de Claude o un acceso instalado). Null si no hay ninguna.
     */
    private static String installedHandler(Context c) {
        PackageManager pm = c.getPackageManager();
        Set<String> browsers = new HashSet<>();
        for (ResolveInfo r : pm.queryIntentActivities(
                new Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com/")), PackageManager.MATCH_ALL)) {
            browsers.add(r.activityInfo.packageName);
        }
        List<ResolveInfo> handlers = pm.queryIntentActivities(
                new Intent(Intent.ACTION_VIEW, Uri.parse(URL)), PackageManager.MATCH_ALL);
        for (ResolveInfo r : handlers) {
            String p = r.activityInfo.packageName;
            if (!browsers.contains(p) && !p.equals(c.getPackageName())) return p;
        }
        return null;
    }
}
