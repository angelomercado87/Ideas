package com.amo.widgets;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

public class PendientesWidget extends Base {
    static final String MARCAR = "com.amo.widgets.MARCAR";

    @Override String titulo() { return "Pendientes"; }

    @Override PendingIntent alTocarFila(Context c) {
        return PendingIntent.getBroadcast(c, 2,
                new Intent(c, PendientesWidget.class).setAction(MARCAR), Datos.MUTABLE);
    }

    @Override public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (MARCAR.equals(i.getAction()) && i.hasExtra("clave")) {
            Datos.alternarHecho(c, i.getStringExtra("clave"));
            refrescar(c, this);
        }
    }
}
