package com.amo.widgets;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Reglas puras (sin Android), para poder probarlas por separado. */
final class Formato {
    private static final Locale ES = new Locale("es", "PE");

    static final class Pendiente {
        final String titulo, origen;
        final LocalDate vence;
        Pendiente(String t, LocalDate v, String o) { titulo = t; vence = v; origen = o; }
        String clave() { return titulo + "|" + vence; }
    }

    /** Los eventos de todo el día se guardan en UTC; el resto, en la hora del celular. */
    static LocalDate dia(long ms, boolean todoElDia, ZoneId zona) {
        return Instant.ofEpochMilli(ms).atZone(todoElDia ? ZoneOffset.UTC : zona).toLocalDate();
    }

    static String nombreDia(LocalDate d, LocalDate hoy) {
        if (d.equals(hoy)) return "Hoy";
        if (d.equals(hoy.plusDays(1))) return "Mañana";
        return d.format(DateTimeFormatter.ofPattern("EEE d MMM", ES));
    }

    static String horario(long ini, long fin, boolean todoElDia, ZoneId zona) {
        if (todoElDia) return "Todo el día";
        DateTimeFormatter f = DateTimeFormatter.ofPattern("HH:mm");
        return f.format(Instant.ofEpochMilli(ini).atZone(zona)) + "–" + f.format(Instant.ofEpochMilli(fin).atZone(zona));
    }

    /** Una línea por pendiente: AAAA-MM-DD | título | origen. Fecha y origen son opcionales. */
    static List<Pendiente> leer(String texto) {
        List<Pendiente> r = new ArrayList<>();
        for (String l : texto.replace("\uFEFF", "").split("\\r?\\n")) {
            l = l.trim();
            if (l.isEmpty() || l.startsWith("#")) continue;
            String[] p = l.split("\\|", -1);
            LocalDate f = null;
            int i = 0;
            if (p.length > 1) {
                try { f = LocalDate.parse(p[0].trim()); i = 1; }
                catch (java.time.format.DateTimeParseException e) { if (p[0].trim().isEmpty()) i = 1; }
            }
            String t = p[i].trim();
            if (!t.isEmpty()) r.add(new Pendiente(t, f, p.length > i + 1 ? p[i + 1].trim() : ""));
        }
        r.sort((a, b) -> (a.vence == null ? LocalDate.MAX : a.vence).compareTo(b.vence == null ? LocalDate.MAX : b.vence));
        return r;
    }

    private Formato() {}
}
