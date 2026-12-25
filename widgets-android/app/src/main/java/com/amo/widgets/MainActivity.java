package com.amo.widgets;

import android.Manifest;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Pantalla de configuración: permiso, archivo de pendientes y colocación de widgets. */
public class MainActivity extends Activity {
    private TextView estado;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        int p = (int) (20 * getResources().getDisplayMetrics().density);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(p, p, p, p);
        estado = new TextView(this);
        estado.setTextSize(16);
        estado.setPadding(0, 0, 0, p);
        l.addView(estado);
        boton(l, "1. Autorizar calendario", v -> pedirCalendario());
        boton(l, "2. Elegir archivo de pendientes", v -> startActivityForResult(
                new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), 2));
        boton(l, "3. Agregar widget Agenda", v -> fijar(AgendaWidget.class));
        boton(l, "4. Agregar widget Pendientes", v -> fijar(PendientesWidget.class));
        ScrollView s = new ScrollView(this);
        s.setFitsSystemWindows(true);
        s.addView(l);
        setContentView(s);
    }

    private void boton(LinearLayout l, String t, View.OnClickListener a) {
        Button b = new Button(this);
        b.setText(t);
        b.setAllCaps(false);
        b.setOnClickListener(a);
        l.addView(b);
    }

    private void pedirCalendario() {
        if (Datos.permisoCalendario(this)) aviso("El calendario ya está autorizado");
        else requestPermissions(new String[]{Manifest.permission.READ_CALENDAR}, 1);
    }

    @Override public void onRequestPermissionsResult(int r, String[] ps, int[] g) {
        if (!Datos.permisoCalendario(this) && !shouldShowRequestPermissionRationale(Manifest.permission.READ_CALENDAR))
            startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName())));
    }

    @Override protected void onActivityResult(int r, int ok, Intent d) {
        super.onActivityResult(r, ok, d);
        if (r != 2 || ok != RESULT_OK || d == null || d.getData() == null) return;
        try {
            getContentResolver().takePersistableUriPermission(d.getData(), Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Datos.prefs(this).edit().putString("uri", d.getData().toString()).remove("copia").apply();
        } catch (SecurityException e) {
            aviso("Esa app no permite acceso permanente. Elige el archivo desde Drive o Descargas.");
        }
    }

    private void fijar(Class<?> w) {
        AppWidgetManager m = getSystemService(AppWidgetManager.class);
        if (!m.isRequestPinAppWidgetSupported() || !m.requestPinAppWidget(new ComponentName(this, w), null, null))
            aviso("Agrégalo manteniendo presionada la pantalla de inicio > Widgets");
    }

    private void aviso(String t) { Toast.makeText(this, t, Toast.LENGTH_LONG).show(); }

    @Override protected void onResume() {
        super.onResume();
        estado.setText("Calendario: " + (Datos.permisoCalendario(this) ? "autorizado" : "falta autorizar")
                + "\nArchivo de pendientes: " + (Datos.prefs(this).contains("uri") ? "elegido" : "falta elegir"));
        Base.refrescar(this, new AgendaWidget());
        Base.refrescar(this, new PendientesWidget());
    }
}
