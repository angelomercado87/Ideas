package com.amo.widgets;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;

/** Comportamiento común de los dos widgets: encabezado, botón de actualizar y lista. */
abstract class Base extends AppWidgetProvider {
    static final String ACTUALIZAR = "com.amo.widgets.ACTUALIZAR";

    abstract String titulo();
    abstract PendingIntent alTocarFila(Context c);

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
            v.setTextViewText(R.id.titulo, titulo());
            v.setTextViewText(R.id.vacio, Datos.mensajeVacio(c, getClass()));
            Intent s = new Intent(c, ListaService.class).putExtra("tipo", getClass().getSimpleName());
            s.setData(Uri.parse("widget://" + getClass().getSimpleName() + "/" + id));
            v.setRemoteAdapter(R.id.lista, s);
            v.setEmptyView(R.id.lista, R.id.vacio);
            v.setPendingIntentTemplate(R.id.lista, alTocarFila(c));
            v.setOnClickPendingIntent(R.id.actualizar, PendingIntent.getBroadcast(c, 0,
                    new Intent(c, getClass()).setAction(ACTUALIZAR), PendingIntent.FLAG_IMMUTABLE));
            v.setOnClickPendingIntent(R.id.titulo, PendingIntent.getActivity(c, 0,
                    new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
            m.updateAppWidget(id, v);
        }
        m.notifyAppWidgetViewDataChanged(ids, R.id.lista);
    }

    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (ACTUALIZAR.equals(i.getAction())) refrescar(c, this);
    }

    static void refrescar(Context c, Base w) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        w.onUpdate(c, m, m.getAppWidgetIds(new ComponentName(c, w.getClass())));
    }
}
