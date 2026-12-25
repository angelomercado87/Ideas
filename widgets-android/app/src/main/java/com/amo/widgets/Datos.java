package com.amo.widgets;

import android.Manifest;
import android.app.PendingIntent;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.provider.CalendarContract.Instances;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class Datos {
    static final int MUTABLE = PendingIntent.FLAG_UPDATE_CURRENT
            | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0);
    static final int DIAS = 7;

    static final class Fila {
        String principal, detalle;
        boolean alerta, hecho;
        Intent toque;
    }

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("datos", Context.MODE_PRIVATE); }

    static boolean permisoCalendario(Context c) {
        return c.checkSelfPermission(Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED;
    }

    static String mensajeVacio(Context c, Class<?> w) {
        if (w == AgendaWidget.class)
            return permisoCalendario(c) ? "Sin reuniones en los próximos 7 días" : "Toca el título para autorizar el calendario";
        return prefs(c).contains("uri") ? "Sin pendientes" : "Toca el título para elegir el archivo";
    }

    static List<Fila> agenda(Context c) {
        List<Fila> r = new ArrayList<>();
        if (!permisoCalendario(c)) return r;
        long ahora = System.currentTimeMillis();
        ZoneId z = ZoneId.systemDefault();
        LocalDate hoy = LocalDate.now(z);
        // Un día de margen hacia atrás: los eventos de todo el día se guardan en UTC.
        Uri u = ContentUris.withAppendedId(ContentUris.withAppendedId(Instances.CONTENT_URI, ahora - 86400000L),
                hoy.plusDays(DIAS).atStartOfDay(z).toInstant().toEpochMilli());
        String[] cols = {Instances.EVENT_ID, Instances.TITLE, Instances.BEGIN, Instances.END, Instances.ALL_DAY, Instances.EVENT_LOCATION};
        try (Cursor q = c.getContentResolver().query(u, cols,
                Instances.VISIBLE + "=1 AND " + Instances.STATUS + " IS NOT 2 AND "
                        + Instances.SELF_ATTENDEE_STATUS + " IS NOT 2", null, Instances.BEGIN)) {
            while (q != null && q.moveToNext()) {
                long ini = q.getLong(2), fin = q.getLong(3);
                boolean todo = q.getInt(4) == 1;
                if (todo ? !Formato.dia(fin, true, z).isAfter(hoy) : fin <= ahora) continue;
                LocalDate d = Formato.dia(ini, todo, z);
                if (d.isBefore(hoy)) d = hoy;
                if (!d.isBefore(hoy.plusDays(DIAS))) continue;
                Fila f = new Fila();
                String t = q.getString(1), lugar = q.getString(5);
                f.principal = t == null || t.isEmpty() ? "(Sin título)" : t;
                f.detalle = Formato.nombreDia(d, hoy) + " · " + Formato.horario(ini, fin, todo, z)
                        + (lugar == null || lugar.isEmpty() ? "" : " · " + lugar);
                f.alerta = !todo && ini <= ahora;
                f.toque = new Intent().putExtra("id", q.getLong(0)).putExtra("inicio", ini).putExtra("fin", fin);
                r.add(f);
            }
        }
        return r;
    }

    static List<Fila> pendientes(Context c) {
        List<Fila> r = new ArrayList<>(), hechas = new ArrayList<>();
        SharedPreferences p = prefs(c);
        String uri = p.getString("uri", null);
        if (uri == null) return r;
        String texto = p.getString("copia", "");
        try {
            texto = leerUri(c, Uri.parse(uri));
            p.edit().putString("copia", texto).apply();
        } catch (Exception e) {
            // Se muestra la última copia, pero avisando que no es la vigente.
            Fila f = new Fila();
            f.principal = "No pude leer el archivo";
            f.detalle = "Se muestra la última copia guardada";
            f.alerta = true;
            r.add(f);
        }
        LocalDate hoy = LocalDate.now();
        Set<String> marcados = p.getStringSet("hechos", new HashSet<>());
        for (Formato.Pendiente x : Formato.leer(texto)) {
            Fila f = new Fila();
            f.hecho = marcados.contains(x.clave());
            boolean vencido = x.vence != null && x.vence.isBefore(hoy);
            f.alerta = vencido && !f.hecho;
            f.principal = (f.hecho ? "☑ " : "☐ ") + x.titulo;
            f.detalle = (x.vence == null ? "Sin fecha" : (vencido ? "Vencido · " : "") + Formato.nombreDia(x.vence, hoy))
                    + (x.origen.isEmpty() ? "" : " · " + x.origen);
            f.toque = new Intent().putExtra("clave", x.clave());
            (f.hecho ? hechas : r).add(f);
        }
        r.addAll(hechas);
        return r;
    }

    static String leerUri(Context c, Uri u) throws Exception {
        try (InputStream in = c.getContentResolver().openInputStream(u)) {
            if (in == null) throw new java.io.IOException("Archivo no disponible");
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            for (int n; (n = in.read(b)) > 0; ) {
                o.write(b, 0, n);
                if (o.size() > 262144) throw new java.io.IOException("Archivo demasiado grande");
            }
            return o.toString("UTF-8");
        }
    }

    static void alternarHecho(Context c, String clave) {
        Set<String> s = new HashSet<>(prefs(c).getStringSet("hechos", new HashSet<>()));
        if (!s.remove(clave)) s.add(clave);
        prefs(c).edit().putStringSet("hechos", s).apply();
    }

    private Datos() {}
}
