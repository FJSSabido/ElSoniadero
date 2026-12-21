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
 * Publica cada sueño guardado como tarea en El Calendiário.
 *
 * Al guardar un sueño se apunta su hora como pendiente. En cuanto hay una pantalla de
 * la app visible y el móvil está desbloqueado, se abre El Calendiário con
 * "?sueno=AAAAMMDDhhmm" (varios sueños separados por comas) y la web crea la tarea
 * «Sueño registrado» ese día a esa hora. Al borrar un sueño se abre igual con
 * "?borrar=AAAAMMDDhhmm" y la web quita su tarea.
 *
 * Si El Calendiário está instalado como app se abre en ella; si no, en el navegador.
 * Los pendientes solo se borran cuando el enlace se ha podido abrir, así que ningún
 * sueño se pierde: si no hay con qué abrirlo, se reintenta la próxima vez.
 */
public final class CalendarLink {

    public static final String URL = "https://elcalendiario.onrender.com/";
    private static final String PREFS = "ercalendario";
    private static final String KEY = "pendientes";
    private static final String KEY_DEL = "borrados";

    private CalendarLink() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String stamp(long created) {
        return new SimpleDateFormat("yyyyMMddHHmm", DreamStore.ES).format(new Date(created));
    }

    private static Set<String> get(Context c, String key) {
        return new HashSet<>(prefs(c).getStringSet(key, new HashSet<>()));
    }

    /** Apunta un sueño recién guardado para publicarlo en El Calendiário. */
    public static synchronized void markPending(Context c, long created) {
        String s = stamp(created);
        Set<String> add = get(c, KEY), del = get(c, KEY_DEL);
        add.add(s);
        del.remove(s);
        prefs(c).edit().putStringSet(KEY, add).putStringSet(KEY_DEL, del).apply();
    }

    /** Apunta un sueño borrado para quitar su tarea de El Calendiário. */
    public static synchronized void markDeleted(Context c, long created) {
        String s = stamp(created);
        Set<String> add = get(c, KEY), del = get(c, KEY_DEL);
        if (!add.remove(s)) del.add(s);          // si aún no se había publicado, basta con no publicarlo
        prefs(c).edit().putStringSet(KEY, add).putStringSet(KEY_DEL, del).apply();
    }

    /** Si hay sueños pendientes (nuevos o borrados) y el móvil está desbloqueado, abre El Calendiário. */
    public static synchronized void flush(Activity a) {
        Set<String> add = get(a, KEY), del = get(a, KEY_DEL);
        if (add.isEmpty() && del.isEmpty()) return;
        if (RingActivity.isLocked(a)) return;   // se intentará al desbloquear y abrir la app

        Uri.Builder b = Uri.parse(URL).buildUpon();
        if (!add.isEmpty()) b.appendQueryParameter("sueno", String.join(",", new TreeSet<>(add)));
        if (!del.isEmpty()) b.appendQueryParameter("borrar", String.join(",", new TreeSet<>(del)));
        Intent i = new Intent(Intent.ACTION_VIEW, b.build()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        String pkg = installedApp(a);
        if (pkg != null) i.setPackage(pkg);     // la app instalada; si no, el navegador
        try {
            a.startActivity(i);
            prefs(a).edit().remove(KEY).remove(KEY_DEL).apply();
        } catch (Exception ignored) {
            // Nada puede abrir el enlace ahora: se queda pendiente y se reintenta
        }
    }

    /**
     * Paquete de la app instalada de El Calendiário (la web añadida a la pantalla de inicio),
     * es decir, una app que abre su enlace y no es un navegador cualquiera. Null si no hay.
     */
    private static String installedApp(Context c) {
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
