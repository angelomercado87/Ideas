package com.amo.widgets;

import static org.junit.Assert.*;

import android.Manifest;
import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ListView;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowContentResolver;

/** Todos los datos de estas pruebas son ficticios. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class WidgetsTest {
    private final Application c = RuntimeEnvironment.getApplication();

    @Before public void calendario() {
        ShadowContentResolver.registerProviderInternal("com.android.calendar", new Calendario());
    }

    @Test public void sinPermisoNoLeeCalendario() {
        assertTrue(Datos.agenda(c).isEmpty());
        assertTrue(Datos.mensajeVacio(c, AgendaWidget.class).contains("autorizar"));
    }

    @Test public void agendaFiltraYOrdena() throws Exception {
        Shadows.shadowOf(c).grantPermissions(Manifest.permission.READ_CALENDAR);
        List<Datos.Fila> f = Datos.agenda(c);
        assertEquals(3, f.size()); // excluye el evento terminado y el de todo el día de ayer
        assertEquals("Ejemplo: reunión en curso", f.get(0).principal);
        assertTrue(f.get(0).alerta);
        assertTrue(f.get(1).detalle.startsWith("Mañana · Todo el día"));
        foto(new AgendaWidget(), "agenda");
    }

    @Test public void pendientesMarcaYConservaCopia() throws Exception {
        LocalDate h = LocalDate.now();
        Uri u = Uri.parse("content://prueba/p.txt");
        String t = h.minusDays(1) + "|Ejemplo: enviar informe|Correo\n" + h + "|Ejemplo: revisar propuesta|Drive\n"
                + h.plusDays(1) + "|Ejemplo: confirmar reunión|Correo\n";
        Datos.prefs(c).edit().putString("uri", u.toString()).commit();
        ShadowContentResolver r = Shadows.shadowOf(c.getContentResolver());
        r.registerInputStreamSupplier(u, () -> new ByteArrayInputStream(t.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        List<Datos.Fila> f = Datos.pendientes(c);
        assertEquals(3, f.size());
        assertTrue(f.get(0).alerta && f.get(0).detalle.startsWith("Vencido"));
        Datos.alternarHecho(c, f.get(1).toque.getStringExtra("clave"));
        f = Datos.pendientes(c);
        assertTrue(f.get(2).hecho && f.get(2).principal.contains("revisar"));
        foto(new PendientesWidget(), "pendientes");
        r.registerInputStreamSupplier(u, () -> { throw new RuntimeException("sin conexión"); });
        f = Datos.pendientes(c);
        assertEquals(4, f.size()); // aviso + última copia
        assertTrue(f.get(0).principal.startsWith("No pude leer"));
    }

    @Test public void pantallaDeConfiguracionAbre() {
        Robolectric.buildActivity(MainActivity.class).setup();
    }

    private void foto(Base w, String nombre) throws Exception {
        int id = Shadows.shadowOf(android.appwidget.AppWidgetManager.getInstance(c)).createWidget(w.getClass(), R.layout.widget);
        ViewGroup v = (ViewGroup) Shadows.shadowOf(android.appwidget.AppWidgetManager.getInstance(c)).getViewFor(id);
        ListaService.Lista l = new ListaService.Lista(c, w instanceof AgendaWidget);
        l.onDataSetChanged();
        ListView lv = v.findViewById(R.id.lista);
        lv.setAdapter(new BaseAdapter() {
            public int getCount() { return l.getCount(); }
            public Object getItem(int i) { return i; }
            public long getItemId(int i) { return i; }
            public View getView(int i, View x, ViewGroup p) { return l.getViewAt(i).apply(c, p); }
        });
        lv.setVisibility(View.VISIBLE);
        v.findViewById(R.id.vacio).setVisibility(View.GONE);
        v.measure(View.MeasureSpec.makeMeasureSpec(640, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(480, View.MeasureSpec.EXACTLY));
        v.layout(0, 0, 640, 480);
        Bitmap b = Bitmap.createBitmap(640, 480, Bitmap.Config.ARGB_8888);
        v.draw(new Canvas(b));
        File d = new File("build/capturas");
        d.mkdirs();
        try (FileOutputStream o = new FileOutputStream(new File(d, nombre + ".png"))) { b.compress(Bitmap.CompressFormat.PNG, 100, o); }
    }

    static class Calendario extends ContentProvider {
        @Override public Cursor query(Uri u, String[] cols, String s, String[] a, String o) {
            MatrixCursor m = new MatrixCursor(cols);
            long n = System.currentTimeMillis(), hr = 3600000;
            LocalDate h = LocalDate.now(ZoneId.systemDefault());
            long hoyUtc = h.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
            m.addRow(new Object[]{1, "Terminado", n - 2 * hr, n - hr, 0, null});
            m.addRow(new Object[]{2, "Ayer", hoyUtc - 24 * hr, hoyUtc, 1, null});
            m.addRow(new Object[]{3, "Ejemplo: reunión en curso", n - hr / 2, n + hr / 2, 0, "Sala 1"});
            m.addRow(new Object[]{4, "Ejemplo: cierre mensual", hoyUtc + 24 * hr, hoyUtc + 48 * hr, 1, null});
            m.addRow(new Object[]{5, "Ejemplo: comité", n + 72 * hr, n + 73 * hr, 0, "Teams"});
            return m;
        }
        @Override public boolean onCreate() { return true; }
        @Override public String getType(Uri u) { return null; }
        @Override public Uri insert(Uri u, ContentValues v) { return null; }
        @Override public int delete(Uri u, String s, String[] a) { return 0; }
        @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
    }
}
